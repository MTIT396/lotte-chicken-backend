package squid_team.project.lotte_chicken_backend.config;

import squid_team.project.lotte_chicken_backend.common.web.response.*;
import squid_team.project.lotte_chicken_backend.controller.dto.auth.*;
import squid_team.project.lotte_chicken_backend.controller.dto.employees.EmployeeResponse;
import squid_team.project.lotte_chicken_backend.controller.dto.roles.*;
import squid_team.project.lotte_chicken_backend.controller.dto.permissions.PermissionResponse;
import squid_team.project.lotte_chicken_backend.controller.dto.store.StoreResponse;
import squid_team.project.lotte_chicken_backend.controller.dto.menu.*;
import squid_team.project.lotte_chicken_backend.service.*;
import squid_team.project.lotte_chicken_backend.service.dto.role.RoleDto;
import squid_team.project.lotte_chicken_backend.service.dto.permission.PermissionDto;
import squid_team.project.lotte_chicken_backend.service.dto.store.StoreDto;

import java.util.List;

/**
 * Documentation-only concrete envelopes for controllers returning ResponseApi<?>.
 */
public final class ApiSchemas {
    public static class PaymentMethod extends ResponseApi<PaymentService.MethodData> {
    }

    public static class PaymentMethods extends ResponseApi<List<PaymentService.MethodData>> {
    }

    public static class Payment extends ResponseApi<PaymentService.PaymentData> {
    }

    public static class Payments extends ResponseApi<PageableObject<List<PaymentService.PaymentData>>> {
    }

    public static class Refund extends ResponseApi<PaymentService.RefundData> {
    }

    public static class Refunds extends ResponseApi<PageableObject<List<PaymentService.RefundData>>> {
    }

    private ApiSchemas() {
    }

    public static class Empty extends ResponseApi<Void> {
    }

    public static class SignIn extends ResponseApi<SignInResponse> {
    }

    public static class Refresh extends ResponseApi<RefreshAccessTokenResponse> {
    }

    public static class Message extends ResponseApi<ResponseMessage> {
    }

    public static class Employee extends ResponseApi<EmployeeResponse> {
    }

    public static class Employees extends ResponseApi<PageableObject<List<EmployeeResponse>>> {
    }

    public static class Roles extends ResponseApi<PageableObject<List<RoleDto>>> {
    }

    public static class Role extends ResponseApi<RoleResponse> {
    }

    public static class EmployeeRoles extends ResponseApi<List<EmployeeRoleResponse>> {
    }

    public static class Permission extends ResponseApi<PermissionResponse> {
    }

    public static class Permissions extends ResponseApi<PageableObject<List<PermissionDto>>> {
    }

    public static class Strings extends ResponseApi<List<String>> {
    }

    public static class Store extends ResponseApi<StoreResponse> {
    }

    public static class Stores extends ResponseApi<PageableObject<List<StoreDto>>> {
    }

    public static class Category extends ResponseApi<MenuCategoryResponse> {
    }

    public static class Categories extends ResponseApi<PageableObject<List<MenuCategoryResponse>>> {
    }

    public static class MenuItem extends ResponseApi<MenuItemResponse> {
    }

    public static class MenuItems extends ResponseApi<PageableObject<List<MenuItemResponse>>> {
    }

    public static class MenuRecipe extends ResponseApi<MenuItemRecipeResponse> {
    }

    public static class StoreMenuItem extends ResponseApi<StoreMenuItemResponse> {
    }

    public static class StoreMenu extends ResponseApi<List<StoreMenuItemResponse>> {
    }

    public static class Supplier extends ResponseApi<SupplierService.SupplierResponseData> {
    }

    public static class Suppliers extends ResponseApi<PageableObject<List<SupplierService.SupplierResponseData>>> {
    }

    public static class Ingredient extends ResponseApi<IngredientService.IngredientData> {
    }

    public static class Ingredients extends ResponseApi<PageableObject<List<IngredientService.IngredientData>>> {
    }

    public static class Recipe extends ResponseApi<RecipeCrudService.RecipeData> {
    }

    public static class Recipes extends ResponseApi<PageableObject<List<RecipeCrudService.RecipeData>>> {
    }

    public static class Purchase extends ResponseApi<PurchaseOrderService.OrderData> {
    }

    public static class Purchases extends ResponseApi<PageableObject<List<PurchaseOrderService.OrderData>>> {
    }

    public static class Inventory extends ResponseApi<List<InventoryService.InventoryData>> {
    }

    public static class Transactions extends ResponseApi<PageableObject<List<InventoryService.TransactionData>>> {
    }

    public static class PosMenu extends ResponseApi<List<OrderService.MenuData>> {
    }

    public static class Order extends ResponseApi<OrderService.OrderData> {
    }

    public static class Orders extends ResponseApi<PageableObject<List<OrderService.OrderData>>> {
    }

    public static class Receipt extends ResponseApi<OrderService.ReceiptData> {
    }

    public static class Task extends ResponseApi<OrderService.TaskData> {
    }

    public static class Tasks extends ResponseApi<PageableObject<List<OrderService.TaskData>>> {
    }
}
