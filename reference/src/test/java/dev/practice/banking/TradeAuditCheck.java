package dev.practice.banking;

import org.junit.jupiter.api.Test;
import static org.hamcrest.Matchers.equalTo;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class TradeAuditCheck extends ApiCheck {
    private static final String TRADE = """
        {"symbol":"INFY","side":"BUY","quantity":100,"price":1500.00}
        """;
    private static final String AMEND = """
        {"price":1510.25}
        """;

    private String book() throws Exception { return "/trades/" + create("/trades", TRADE, "asha"); }

    @Test void fullHistoryIncludesWhoWhenAndPriceDelta() throws Exception {
        String url = book();
        mvc.perform(get(url)).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("BOOKED"))
                .andExpect(jsonPath("$.quantity").value(100));
        send(patch(url), AMEND, "ravi").andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(equalTo(1510.25), Double.class));
        mvc.perform(get(url)).andExpect(jsonPath("$.price").value(equalTo(1510.25), Double.class));
        send(delete(url), null, "dev").andExpect(status().isNoContent());
        mvc.perform(get(url)).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
        mvc.perform(get(url + "/audit")).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].action").value("CREATE"))
                .andExpect(jsonPath("$[0].actor").value("asha"))
                .andExpect(jsonPath("$[0].newPrice").value(equalTo(1500.0), Double.class))
                .andExpect(jsonPath("$[1].action").value("AMEND"))
                .andExpect(jsonPath("$[1].actor").value("ravi"))
                .andExpect(jsonPath("$[1].occurredAt").isNotEmpty())
                .andExpect(jsonPath("$[1].oldPrice").value(equalTo(1500.0), Double.class))
                .andExpect(jsonPath("$[1].newPrice").value(equalTo(1510.25), Double.class))
                .andExpect(jsonPath("$[2].action").value("CANCEL"))
                .andExpect(jsonPath("$[2].actor").value("dev"))
                .andExpect(jsonPath("$[2].oldPrice").value(equalTo(1510.25), Double.class));
    }

    @Test void cancellationIsIdempotentAndFinal() throws Exception {
        String url = book();
        send(delete(url), null, "asha").andExpect(status().isNoContent());
        send(delete(url), null, "asha").andExpect(status().isNoContent());
        send(patch(url), AMEND, "asha").andExpect(status().isConflict());
        mvc.perform(get(url + "/audit")).andExpect(jsonPath("$", hasSize(2)));
    }

    @Test void noOpAndFailedAmendmentLeaveNoEvent() throws Exception {
        String url = book();
        send(patch(url), "{\"price\":1500.0}", "ravi").andExpect(status().isOk());
        send(patch(url), "{\"price\":0}", "ravi").andExpect(status().isBadRequest());
        mvc.perform(get(url + "/audit")).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get(url)).andExpect(jsonPath("$.price").value(equalTo(1500.0), Double.class));
    }

    @Test void rejectsBadActorAndBadTrade() throws Exception {
        send(post("/trades"), TRADE, null).andExpect(status().isBadRequest());
        send(post("/trades"), TRADE, " ").andExpect(status().isBadRequest());
        send(post("/trades"), TRADE.replace("100,", "0,"), "asha").andExpect(status().isBadRequest());
        send(post("/trades"), TRADE.replace("1500.00", "-1"), "asha").andExpect(status().isBadRequest());
    }

    @Test void historyIsScopedToAnExistingTrade() throws Exception {
        String first = book();
        String second = book();
        send(patch(first), AMEND, "dev").andExpect(status().isOk());
        mvc.perform(get(second + "/audit")).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/trades/999999/audit")).andExpect(status().isNotFound());
    }
}
