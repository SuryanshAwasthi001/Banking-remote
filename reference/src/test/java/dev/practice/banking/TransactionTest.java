package dev.practice.banking;

import dev.practice.banking.trade.Trade;
import dev.practice.banking.trade.TradeInput;
import dev.practice.banking.trade.TradeService;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.hamcrest.Matchers.hasSize;

// These reference-only checks use the internal service or simultaneous HTTP requests.
// Each call runs in its own real transaction. There is no test-wide transaction.
class TransactionTest extends ApiCheck {
    @Autowired JdbcTemplate db;
    @Autowired TradeService trades;

    @Test void auditFailureRollsBackTheTradeWrite() {
        var input = new TradeInput("INFY", Trade.Side.BUY, 100, new BigDecimal("1500.00"));
        long id = trades.book(input, "asha").id();
        Long count = db.queryForObject("select count(*) from trades", Long.class);

        // Force an actual insert failure only for this test's actor.
        db.execute("alter table trade_audit add constraint simulate_outage check (actor <> 'fail_test')");
        try {
            assertThatThrownBy(() -> trades.book(input, "fail_test"))
                    .isInstanceOf(DataIntegrityViolationException.class);
            assertThat(db.queryForObject("select count(*) from trades", Long.class)).isEqualTo(count);
            assertThatThrownBy(() -> trades.amend(id, new BigDecimal("1600.00"), "fail_test"))
                    .isInstanceOf(DataIntegrityViolationException.class);
            assertThat(trades.get(id).price()).isEqualByComparingTo("1500.00");
            assertThat(trades.audit(id)).hasSize(1);
        } finally {
            db.execute("alter table trade_audit drop constraint simulate_outage");
        }
    }

    @Test void onlyOneReviewerWins() throws Exception {
        long id = create("/limit-requests", "{\"counterparty\":\"CP-3\",\"amount\":50}", "asha");
        String url = "/limit-requests/" + id + "/decision";
        var results = race(
            () -> send(post(url), "{\"decision\":\"APPROVE\"}", "dev").andReturn().getResponse().getStatus(),
            () -> send(post(url), "{\"decision\":\"REJECT\"}", "ravi").andReturn().getResponse().getStatus());
        assertThat(results).containsExactlyInAnyOrder(200, 409);
    }

    @Test void competingFillsCannotOverfillAnOrder() throws Exception {
        long id = create("/orders", "{\"symbol\":\"INFY\",\"quantity\":100}", null);
        String url = "/orders/" + id + "/fills";
        var results = race(
            () -> send(post(url), "{\"executionRef\":\"A\",\"quantity\":70}", null).andReturn().getResponse().getStatus(),
            () -> send(post(url), "{\"executionRef\":\"B\",\"quantity\":70}", null).andReturn().getResponse().getStatus());
        assertThat(results).containsExactlyInAnyOrder(201, 409);
        mvc.perform(get(url)).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/orders/" + id)).andExpect(jsonPath("$.remainingQuantity").value(30));
    }

    private List<Integer> race(Callable<Integer> a, Callable<Integer> b) throws Exception {
        var start = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var first = pool.submit(() -> { start.await(); return a.call(); });
            var second = pool.submit(() -> { start.await(); return b.call(); });
            start.countDown();
            return List.of(first.get(15, TimeUnit.SECONDS), second.get(15, TimeUnit.SECONDS));
        }
    }
}
