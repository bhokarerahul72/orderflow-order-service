package io.orderflow.orders.persistence;

import static org.junit.jupiter.api.Assertions.*;
import io.orderflow.orders.domain.OrderStatus;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class OrderEntityTest {
    @Test void onlyPendingOrdersCanTransitionToTerminalStatus(){
        var order=new OrderEntity(UUID.randomUUID(),"CUST-1",Instant.now());
        order.addItem("PROD-1",1);
        order.confirm(Instant.now());
        order.reject("INSUFFICIENT_STOCK",Instant.now());
        assertEquals(OrderStatus.CONFIRMED,order.getStatus());
        assertNull(order.getRejectionCode());
    }
}
