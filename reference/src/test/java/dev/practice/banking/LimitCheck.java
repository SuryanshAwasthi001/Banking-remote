package dev.practice.banking;

import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class LimitCheck extends ApiCheck {
    private static final String LIMIT = """
        {"counterparty":"CP-42","amount":250000.00}
        """;
    private static final String YES = "{\"decision\":\"APPROVE\"}";
    private static final String NO = "{\"decision\":\"REJECT\"}";

    private String request() throws Exception {
        return "/limit-requests/" + create("/limit-requests", LIMIT, "asha");
    }

    @Test void makerCannotApproveOrRejectOwnRequest() throws Exception {
        String url = request();
        send(post(url + "/decision"), YES, "asha").andExpect(status().isForbidden());
        send(post(url + "/decision"), NO, "asha").andExpect(status().isForbidden());
        mvc.perform(get(url)).andExpect(status().isOk())
                .andExpect(jsonPath("$.requestedBy").value("asha"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test void firstDecisionIsFinal() throws Exception {
        String url = request();
        send(post(url + "/decision"), YES, "ravi").andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
        send(post(url + "/decision"), NO, "dev").andExpect(status().isConflict());
        mvc.perform(get(url)).andExpect(jsonPath("$.reviewedBy").value("ravi"))
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test void rejectionMovesRequestOutOfPendingList() throws Exception {
        long id = create("/limit-requests", LIMIT, "asha");
        int number = Math.toIntExact(id);
        mvc.perform(get("/limit-requests?status=PENDING")).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem(number)));
        send(post("/limit-requests/" + id + "/decision"), NO, "dev").andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"));
        mvc.perform(get("/limit-requests?status=PENDING"))
                .andExpect(jsonPath("$[*].id", not(hasItem(number))));
        mvc.perform(get("/limit-requests?status=REJECTED"))
                .andExpect(jsonPath("$[*].id", hasItem(number)));
    }

    @Test void validatesMakerAmountAndDecision() throws Exception {
        send(post("/limit-requests"), LIMIT, null).andExpect(status().isBadRequest());
        send(post("/limit-requests"), LIMIT.replace("250000.00", "0"), "asha").andExpect(status().isBadRequest());
        send(post("/limit-requests"), LIMIT.replace("250000.00", "1.234"), "asha").andExpect(status().isBadRequest());
        String url = request();
        send(post(url + "/decision"), "{}", "ravi").andExpect(status().isBadRequest());
        send(post(url + "/decision"), YES, null).andExpect(status().isBadRequest());
    }

    @Test void unknownRequestCannotBeDecided() throws Exception {
        send(post("/limit-requests/999999/decision"), YES, "ravi").andExpect(status().isNotFound());
    }
}
