package squid_team.project.lotte_chicken_backend.service;

import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class ServiceLayerBoundaryTest {
    @Test
    void moduleServicesDependOnProvidersAndProcessorsInsteadOfRepositories() {
        for (Class<?> service : new Class<?>[]{SupplierService.class, IngredientService.class,
                InventoryService.class, PurchaseOrderService.class, RecipeCrudService.class, OrderService.class, PaymentService.class}) {
            Set<String> dependencies = Arrays.stream(service.getDeclaredFields())
                    .map(field -> field.getType().getPackageName()).collect(Collectors.toSet());
            assertTrue(dependencies.stream().anyMatch(p -> p.contains(".service.provider.internal")), service.getSimpleName());
            assertTrue(dependencies.stream().anyMatch(p -> p.contains(".service.processor.internal")), service.getSimpleName());
            assertFalse(dependencies.stream().anyMatch(p -> p.contains(".repository")), service.getSimpleName());
        }
    }
}
