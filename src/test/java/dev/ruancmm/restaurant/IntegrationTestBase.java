package dev.ruancmm.restaurant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import dev.ruancmm.restaurant.payments.internal.GatewayResult;
import dev.ruancmm.restaurant.payments.internal.PaymentClient;
import dev.ruancmm.restaurant.payments.internal.PaymentStatus;
import dev.ruancmm.restaurant.support.TestApi;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public abstract class IntegrationTestBase {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected JdbcTemplate jdbc;

    @MockitoBean
    protected PaymentClient paymentClient;

    protected TestApi api;

    @BeforeEach
    void setUp() {
        api = new TestApi(mockMvc);
        jdbc.execute("""
            TRUNCATE payments, bill_closings, order_items, orders,
                     products, product_categories, restaurant_tables
            RESTART IDENTITY CASCADE
            """);
        when(paymentClient.process(any()))
            .thenReturn(new GatewayResult(PaymentStatus.APPROVED, UUID.randomUUID().toString()));
    }
}
