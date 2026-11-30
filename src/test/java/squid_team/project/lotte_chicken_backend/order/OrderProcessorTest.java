package squid_team.project.lotte_chicken_backend.order;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockMakers;
import squid_team.project.lotte_chicken_backend.exception.*;
import squid_team.project.lotte_chicken_backend.repository.JpaStoresRepository;
import squid_team.project.lotte_chicken_backend.repository.inventory.*;
import squid_team.project.lotte_chicken_backend.repository.menu.*;
import squid_team.project.lotte_chicken_backend.repository.model.*;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.repository.model.inventory.*;
import squid_team.project.lotte_chicken_backend.repository.model.menu.*;
import squid_team.project.lotte_chicken_backend.repository.model.order.*;
import squid_team.project.lotte_chicken_backend.repository.order.*;
import squid_team.project.lotte_chicken_backend.service.OrderService.ItemIn;
import squid_team.project.lotte_chicken_backend.service.processor.internal.order.DefaultOrderProcessor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderProcessorTest {
    JpaOrdersRepository orders;
    JpaPreparationTasksRepository tasks;
    JpaStoresRepository stores;
    JpaStoreMenuItemsRepository menu;
    JpaRecipesRepository recipes;
    JpaRecipeItemsRepository recipeItems;
    JpaInventoryBatchesRepository batches;
    JpaInventoryTransactionsRepository transactions;
    DefaultOrderProcessor processor;
    JpaEmployee actor;
    JpaOrder order;
    JpaStoreMenuItem configured;

    private static <T> T stub(Class<T> type) {
        return mock(type, withSettings().mockMaker(MockMakers.SUBCLASS));
    }

    @BeforeEach
    void setup() {
        orders = stub(JpaOrdersRepository.class);
        tasks = stub(JpaPreparationTasksRepository.class);
        stores = stub(JpaStoresRepository.class);
        menu = stub(JpaStoreMenuItemsRepository.class);
        recipes = stub(JpaRecipesRepository.class);
        recipeItems = stub(JpaRecipeItemsRepository.class);
        batches = stub(JpaInventoryBatchesRepository.class);
        transactions = stub(JpaInventoryTransactionsRepository.class);
        processor = new DefaultOrderProcessor(orders, tasks, stores, menu, recipes, recipeItems, batches, transactions,
                stub(squid_team.project.lotte_chicken_backend.repository.payment.JpaPaymentsRepository.class),
                stub(squid_team.project.lotte_chicken_backend.repository.payment.JpaRefundsRepository.class));
        actor = new JpaEmployee();
        actor.setId(10L);
        actor.setStoreId(1L);
        var store = new JpaStore();
        store.setId(1L);
        store.setStatus(GeneralStatus.ACTIVE);
        var category = new JpaMenuCategory();
        category.setStatus(GeneralStatus.ACTIVE);
        var item = new JpaMenuItem();
        item.setId(20L);
        item.setName("Chicken");
        item.setStatus(GeneralStatus.ACTIVE);
        item.setCategory(category);
        configured = new JpaStoreMenuItem();
        configured.setStore(store);
        configured.setMenuItem(item);
        configured.setIsAvailable(true);
        configured.setSellingPrice(new BigDecimal("35000.50"));
        when(menu.findByStoreIdAndMenuItemId(1L, 20L)).thenReturn(Optional.of(configured));
        when(stores.findById(1L)).thenReturn(Optional.of(store));
        when(orders.saveAndFlush(any())).thenAnswer(x -> x.getArgument(0));
        order = new JpaOrder();
        order.setId(30L);
        order.setOrderCode("ORD-TEST");
        order.setStore(store);
        order.setEmployee(actor);
        when(orders.lockById(30L, 1L)).thenReturn(Optional.of(order));
    }

    private JpaOrderItem add(int quantity) {
        processor.add(30L, actor, new ItemIn(20L, quantity, new BigDecimal("1000")));
        var item = order.getItems().getLast();
        item.setId((long) order.getItems().size());
        return item;
    }

    private JpaPreparationTask queuedTask() {
        var item = add(2);
        order.setStatus(OrderStatus.PAID);
        var recipe = new JpaRecipe();
        recipe.setId(40L);
        var task = new JpaPreparationTask();
        task.setId(50L);
        task.setOrderItem(item);
        task.setRecipe(recipe);
        task.setQuantity(2);
        task.getIngredients().put(60L, new BigDecimal("0.250"));
        when(tasks.findOrderId(50L, 1L)).thenReturn(Optional.of(30L));
        when(tasks.findById(50L)).thenReturn(Optional.of(task));
        return task;
    }

    private JpaInventoryBatch batch(String quantity, LocalDate expiry) {
        var batch = new JpaInventoryBatch();
        batch.setRemainingQuantity(new BigDecimal(quantity));
        batch.setExpiryDate(expiry);
        batch.setUnitCost(new BigDecimal("100"));
        return batch;
    }

    @Test
    void createsSnapshotsAndCalculatesBothDiscountsExactly() {
        var created = processor.create(actor, null, "Note", new BigDecimal("500"),
                List.of(new ItemIn(20L, 2, new BigDecimal("1000"))));
        assertEquals(new BigDecimal("69001.00"), created.getSubtotal());
        assertEquals(new BigDecimal("68501.00"), created.getTotalAmount());
        assertEquals(OrderStatus.DRAFT, created.getStatus());
        configured.getMenuItem().setName("Renamed");
        configured.setSellingPrice(BigDecimal.ONE);
        assertEquals("Chicken", created.getItems().getFirst().getItemName());
        assertEquals(new BigDecimal("35000.50"), created.getItems().getFirst().getUnitPrice());
    }

    @Test
    void rejectsZeroNegativeAndExcessiveQuantityAndMoneyPrecision() {
        for (int qty : new int[]{0, -1, 10000})
            assertThrows(IllegalArgumentException.class, () -> processor.create(actor, null, null, null,
                    List.of(new ItemIn(20L, qty, null))));
        assertThrows(IllegalArgumentException.class, () -> processor.create(actor, null, null, new BigDecimal("0.001"), List.of()));
        assertThrows(IllegalArgumentException.class, () -> processor.create(actor, null, null, new BigDecimal("10000000000"), List.of()));
        assertThrows(IllegalArgumentException.class, () -> processor.create(actor, null, null, null,
                List.of(new ItemIn(20L, 1, new BigDecimal("35001")))));
    }

    @Test
    void rejectsUnavailableMenuItem() {
        configured.setIsAvailable(false);
        assertThrows(OrderConflictException.class, () -> add(1));
    }

    @Test
    void editingReopensConfirmedOrderAndRetainsOriginalPrice() {
        var item = add(2);
        processor.confirm(30L, actor);
        configured.setSellingPrice(BigDecimal.ONE);
        processor.update(30L, item.getId(), actor, 3, null);
        assertEquals(OrderStatus.DRAFT, order.getStatus());
        assertEquals(new BigDecimal("104001.50"), order.getTotalAmount());
    }

    @Test
    void removingLastItemClearsOrderDiscount() {
        var item = add(1);
        order.setDiscountAmount(BigDecimal.TEN);
        processor.remove(30L, item.getId(), actor);
        assertTrue(order.getItems().isEmpty());
        assertEquals(0, order.getTotalAmount().signum());
        assertEquals(0, order.getDiscountAmount().signum());
    }

    @Test
    void rejectsForeignItemAndForeignStore() {
        add(1);
        assertThrows(ResourceNotFound.class, () -> processor.remove(30L, 999L, actor));
        actor.setStoreId(2L);
        assertThrows(ResourceNotFound.class, () -> processor.confirm(30L, actor));
    }

    @Test
    void rejectsEmptyConfirmationAndPaymentWithoutConfirmation() {
        assertThrows(OrderConflictException.class, () -> processor.confirm(30L, actor));
        add(1);
        assertThrows(OrderConflictException.class, () -> processor.pay(30L, actor, new BigDecimal("50000")));
        verifyNoInteractions(tasks);
    }

    @Test
    void paymentSnapshotsRecipeAndIsIdempotent() {
        add(2);
        processor.confirm(30L, actor);
        var recipe = new JpaRecipe();
        recipe.setId(40L);
        var ingredient = new JpaIngredient();
        ingredient.setId(60L);
        ingredient.setStatus(GeneralStatus.ACTIVE);
        var component = new JpaRecipeItem();
        component.setIngredient(ingredient);
        component.setQuantityRequired(new BigDecimal("0.250"));
        when(recipes.findEffective(eq(20L), eq(RecipeStatus.ACTIVE), any(), any())).thenReturn(List.of(recipe));
        when(recipeItems.findRecipeItems(40L)).thenReturn(List.of(component));
        processor.pay(30L, actor, new BigDecimal("100000"));
        processor.pay(30L, actor, new BigDecimal("100000.00"));
        assertEquals(OrderStatus.PAID, order.getStatus());
        assertEquals(order.getTotalAmount(), order.getPaidAmount());
        assertNotNull(order.getPaidAt());
        verify(tasks, times(1)).saveAll(argThat(list -> {
            var task = list.iterator().next();
            return task.getIngredients().get(60L).compareTo(new BigDecimal("0.250")) == 0 && task.getQuantity() == 2;
        }));
        verifyNoInteractions(batches, transactions);
        assertThrows(OrderConflictException.class, () -> processor.pay(30L, actor, new BigDecimal("200000")));
    }

    @Test
    void insufficientPaymentOrMissingRecipeDoesNotMarkPaid() {
        add(1);
        processor.confirm(30L, actor);
        assertThrows(IllegalArgumentException.class, () -> processor.pay(30L, actor, BigDecimal.ONE));
        assertThrows(OrderConflictException.class, () -> processor.pay(30L, actor, new BigDecimal("50000")));
        assertNull(order.getPaidAt());
        assertEquals(OrderStatus.PENDING_PAYMENT, order.getStatus());
        verifyNoInteractions(tasks, transactions);
    }

    @Test
    void cancelsUnpaidOrderAndRejectsPaidCancellationAndEditing() {
        var item = add(1);
        processor.cancel(30L, actor, "Customer changed mind");
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertEquals(PreparationStatus.CANCELLED, item.getPreparationStatus());
        assertThrows(OrderConflictException.class, () -> add(1));
        order.setStatus(OrderStatus.PAID);
        assertThrows(OrderConflictException.class, () -> processor.cancel(30L, actor, "Reason"));
        verifyNoInteractions(transactions);
    }

    @Test
    void startingUsesFifoSkipsExpiredStockAndConsumesOnlyOnce() {
        var task = queuedTask();
        var expired = batch("10", LocalDate.now().minusDays(1));
        var first = batch("0.300", null);
        var second = batch("1.000", LocalDate.now().plusDays(1));
        when(batches.findAvailable(1L, 60L)).thenReturn(List.of(expired, first, second));
        processor.start(50L, actor);
        processor.start(50L, actor);
        assertEquals(new BigDecimal("10"), expired.getRemainingQuantity());
        assertEquals(new BigDecimal("0.000"), first.getRemainingQuantity());
        assertEquals(new BigDecimal("0.800"), second.getRemainingQuantity());
        assertEquals(PreparationStatus.PREPARING, task.getStatus());
        assertEquals(OrderStatus.PREPARING, order.getStatus());
        assertEquals(actor, task.getEmployee());
        verify(transactions, times(1)).save(argThat(tx -> tx.getItems().size() == 2
                && tx.getTransactionType() == InventoryTransactionType.PRODUCTION_CONSUMPTION));
    }

    @Test
    void insufficientStockDoesNotMutateBatchesOrStartTask() {
        var task = queuedTask();
        var available = batch("0.200", null);
        when(batches.findAvailable(1L, 60L)).thenReturn(List.of(available));
        assertThrows(OrderConflictException.class, () -> processor.start(50L, actor));
        assertEquals(new BigDecimal("0.200"), available.getRemainingQuantity());
        assertEquals(PreparationStatus.QUEUED, task.getStatus());
        assertEquals(OrderStatus.PAID, order.getStatus());
        verifyNoInteractions(transactions);
    }

    @Test
    void cannotCompleteQueuedTask() {
        queuedTask();
        assertThrows(OrderConflictException.class, () -> processor.complete(50L, actor));
    }

    @Test
    void orderCompletesOnlyWhenAllLinesComplete() {
        var task = queuedTask();
        task.setStatus(PreparationStatus.PREPARING);
        task.setStartedAt(LocalDateTime.now());
        order.setStatus(OrderStatus.PREPARING);
        var second = new JpaOrderItem();
        second.setPreparationStatus(PreparationStatus.PREPARING);
        order.getItems().add(second);
        processor.complete(50L, actor);
        assertEquals(OrderStatus.PREPARING, order.getStatus());
        assertEquals(PreparationStatus.COMPLETED, task.getStatus());
        assertNotNull(task.getCompletedAt());
        // Retrying a completed task must not advance another line.
        processor.complete(50L, actor);
        assertEquals(OrderStatus.PREPARING, order.getStatus());
        second.setPreparationStatus(PreparationStatus.COMPLETED);
        task.setStatus(PreparationStatus.PREPARING);
        processor.complete(50L, actor);
        assertEquals(OrderStatus.COMPLETED, order.getStatus());
        verifyNoInteractions(transactions);
    }
}
