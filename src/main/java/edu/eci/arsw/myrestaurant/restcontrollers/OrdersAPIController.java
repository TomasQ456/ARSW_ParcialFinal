package edu.eci.arsw.myrestaurant.restcontrollers;

import edu.eci.arsw.myrestaurant.model.Order;
import edu.eci.arsw.myrestaurant.services.OrderServicesException;
import edu.eci.arsw.myrestaurant.services.RestaurantOrderServices;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
public class OrdersAPIController {

    @Autowired
    private RestaurantOrderServices orderServices;

    @GetMapping
    public ResponseEntity<?> getOrders() {
        try {
            List<OrderResponse> response = new ArrayList<>();
            for (Integer tableNumber : orderServices.getTablesWithOrders()) {
                Order order = orderServices.getTableOrder(tableNumber);
                int total = orderServices.calculateTableBill(tableNumber);
                response.add(new OrderResponse(tableNumber, order.getOrderAmountsMap(), total));
            }
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (OrderServicesException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    public record OrderResponse(int tableNumber, Map<String, Integer> products, int total) {
    }
}