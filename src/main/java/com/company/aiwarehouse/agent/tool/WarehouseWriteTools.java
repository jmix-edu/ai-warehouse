package com.company.aiwarehouse.agent.tool;

import com.company.aiwarehouse.agent.dto.ReplenishmentDto;
import com.company.aiwarehouse.agent.dto.ReserveResult;
import com.company.aiwarehouse.entity.Product;
import com.company.aiwarehouse.entity.ReplenishmentRequest;
import com.company.aiwarehouse.entity.StockItem;
import com.company.aiwarehouse.entity.Warehouse;
import io.jmix.core.DataManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.UUID;

@Component
public class WarehouseWriteTools {

    private static final Logger log = LoggerFactory.getLogger("AGENT_TOOLS");

    static final int MAX_REASON_LENGTH = 512;
    static final int MAX_QUANTITY_PER_REQUEST = 1000;
    static final Set<String> ALLOWED_STATUSES = Set.of("NEW", "APPROVED", "REJECTED");

    private final DataManager dataManager;

    public WarehouseWriteTools(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    @Tool(description =
            "Reserve a given quantity of a product at a specific warehouse. " +
            "Returns the actually reserved quantity, which may be less than requested if stock is insufficient. " +
            "Use only after stock has been checked with getStock.")
    @Transactional
    public ReserveResult reserveStock(
            @ToolParam(description = "product id (UUID)") String productId,
            @ToolParam(description = "warehouse id (UUID)") String warehouseId,
            @ToolParam(description = "quantity to reserve, positive integer") int quantity) {

        log.info(">>> reserveStock(productId=\"{}\", warehouseId=\"{}\", quantity={})",
                productId, warehouseId, quantity);

        if (quantity <= 0) {
            log.info("<<< reserveStock -> rejected: quantity must be positive");
            return new ReserveResult(0, "Quantity must be positive");
        }

        UUID pid = UUID.fromString(productId);
        UUID wid = UUID.fromString(warehouseId);

        StockItem item = dataManager.load(StockItem.class)
                .query("select s from StockItem s " +
                       "where s.product.id = :pid and s.warehouse.id = :wid")
                .parameter("pid", pid)
                .parameter("wid", wid)
                .optional()
                .orElse(null);

        if (item == null) {
            return new ReserveResult(0, "No stock record for this product at this warehouse");
        }

        int available = item.getQuantity() - item.getReserved();
        int reserved = Math.min(available, quantity);

        if (reserved == 0) {
            return new ReserveResult(0, "No stock available to reserve");
        }

        item.setReserved(item.getReserved() + reserved);
        dataManager.save(item);

        String note = reserved < quantity
                ? "Reserved less than requested: only " + reserved + " available"
                : null;
        ReserveResult result = new ReserveResult(reserved, note);
        log.info("<<< reserveStock -> reserved={}, note=\"{}\"", reserved, note);
        return result;
    }

    @Tool(description =
            "Create a replenishment request for a product at a specific warehouse. " +
            "Use when the user explicitly asks to order or replenish stock.")
    @Transactional
    public ReplenishmentDto createReplenishmentRequest(
            @ToolParam(description = "product id (UUID)") String productId,
            @ToolParam(description = "warehouse id (UUID)") String warehouseId,
            @ToolParam(description = "quantity to order, positive integer") int quantity,
            @ToolParam(description = "free-form reason from the user, optional") String reason) {

        log.info(">>> createReplenishmentRequest(productId=\"{}\", warehouseId=\"{}\", quantity={}, reason=\"{}\")",
                productId, warehouseId, quantity, reason);

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (quantity > MAX_QUANTITY_PER_REQUEST) {
            throw new IllegalArgumentException(
                    "Quantity exceeds the per-request limit of " + MAX_QUANTITY_PER_REQUEST);
        }

        String safeReason = reason == null
                ? null
                : reason.substring(0, Math.min(reason.length(), MAX_REASON_LENGTH));

        String status = "NEW";
        if (!ALLOWED_STATUSES.contains(status)) {
            throw new IllegalStateException("Unsupported status: " + status);
        }

        Product product = dataManager.load(Product.class)
                .id(UUID.fromString(productId))
                .one();
        Warehouse warehouse = dataManager.load(Warehouse.class)
                .id(UUID.fromString(warehouseId))
                .one();

        ReplenishmentRequest req = dataManager.create(ReplenishmentRequest.class);
        req.setProduct(product);
        req.setWarehouse(warehouse);
        req.setQuantity(quantity);
        req.setReason(safeReason);
        req.setStatus(status);
        req.setInitiatedByAgent(true);

        ReplenishmentRequest saved = dataManager.save(req);
        ReplenishmentDto dto = ReplenishmentDto.from(saved);
        log.info("<<< createReplenishmentRequest -> id={}, status={}", dto.id(), dto.status());
        return dto;
    }
}
