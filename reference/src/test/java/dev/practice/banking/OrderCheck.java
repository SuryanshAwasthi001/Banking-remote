package dev.practice.banking;

import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class OrderCheck extends ApiCheck {
    private static final String ORDER = """
        {"symbol":"INFY","quantity":100}
        """;

    private String open() throws Exception { return "/orders/" + create("/orders", ORDER, null); }

    private String fill(String ref, int qty) {
        return """
            {"executionRef":"%s","quantity":%d}
            """.formatted(ref, qty);
    }

    @Test void partialThenFull() throws Exception {
        String url = open();
        mvc.perform(get(url)).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.remainingQuantity").value(100));
        send(post(url + "/fills"), fill("E1", 40), null).andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PARTIALLY_FILLED"))
                .andExpect(jsonPath("$.filledQuantity").value(40))
                .andExpect(jsonPath("$.remainingQuantity").value(60));
        send(post(url + "/fills"), fill("E2", 60), null).andExpect(status().isCreated());
        mvc.perform(get(url)).andExpect(jsonPath("$.status").value("FILLED"))
                .andExpect(jsonPath("$.filledQuantity").value(100))
                .andExpect(jsonPath("$.remainingQuantity").value(0));
        mvc.perform(get(url + "/fills")).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].executionRef").value("E1"))
                .andExpect(jsonPath("$[1].quantity").value(60));
    }

    @Test void replayAfterCompletionDoesNotDoubleCount() throws Exception {
        String url = open() + "/fills";
        send(post(url), fill("E1", 100), null).andExpect(status().isCreated());
        send(post(url), fill("E1", 100), null).andExpect(status().isOk())
                .andExpect(jsonPath("$.filledQuantity").value(100));
        send(post(url), fill("E1", 99), null).andExpect(status().isConflict());
        mvc.perform(get(url)).andExpect(jsonPath("$", hasSize(1)));
    }

    @Test void overfillLeavesOrderAndHistoryUntouched() throws Exception {
        String url = open();
        send(post(url + "/fills"), fill("E1", 40), null).andExpect(status().isCreated());
        send(post(url + "/fills"), fill("E2", 61), null).andExpect(status().isConflict());
        mvc.perform(get(url)).andExpect(jsonPath("$.remainingQuantity").value(60));
        mvc.perform(get(url + "/fills")).andExpect(jsonPath("$", hasSize(1)));
    }

    @Test void executionReferencesAreScopedToOneOrder() throws Exception {
        String first = open();
        String second = open();
        send(post(first + "/fills"), fill("E1", 10), null).andExpect(status().isCreated());
        send(post(second + "/fills"), fill("E1", 20), null).andExpect(status().isCreated())
                .andExpect(jsonPath("$.filledQuantity").value(20));
    }

    @Test void rejectsInvalidOrderExecutionAndUnknownId() throws Exception {
        send(post("/orders"), ORDER.replace("100", "0"), null).andExpect(status().isBadRequest());
        String url = open() + "/fills";
        send(post(url), fill("E1", -1), null).andExpect(status().isBadRequest());
        send(post(url), fill("", 1), null).andExpect(status().isBadRequest());
        send(post("/orders/999999/fills"), fill("E1", 1), null).andExpect(status().isNotFound());
    }
}
