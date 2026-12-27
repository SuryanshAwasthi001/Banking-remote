package dev.practice.banking;

import org.junit.jupiter.api.Test;
import static org.hamcrest.Matchers.equalTo;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class InstrumentCheck extends ApiCheck {
    private static final String EQUITY = """
        {"isin":"INE009A01021","name":"Infosys","type":"EQUITY","currency":"INR"}
        """;
    private static final String BOND = """
        {"isin":"US91282CJL63","name":"Example bond","type":"BOND","currency":"USD"}
        """;

    @Test void createReadReplaceAndDelete() throws Exception {
        long id = create("/instruments", EQUITY, null);
        String url = "/instruments/" + id;
        mvc.perform(get(url)).andExpect(status().isOk())
                .andExpect(jsonPath("$.isin").value("INE009A01021"))
                .andExpect(jsonPath("$.currency").value("INR"));
        send(put(url), EQUITY.replace("Infosys", "Infosys Ltd"), null).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(equalTo(id), Long.class));
        mvc.perform(get(url)).andExpect(jsonPath("$.name").value("Infosys Ltd"));
        mvc.perform(delete(url)).andExpect(status().isNoContent());
        mvc.perform(get(url)).andExpect(status().isNotFound());
    }

    @Test void duplicateIsinConflicts() throws Exception {
        String input = EQUITY.replace("INE009A01021", "US0378331005");
        create("/instruments", input, null);
        send(post("/instruments"), input, null).andExpect(status().isConflict());
    }

    @Test void listAndFilterUseStoredRows() throws Exception {
        create("/instruments", BOND, null);
        create("/instruments", EQUITY.replace("INE009A01021", "US5949181045"), null);
        mvc.perform(get("/instruments")).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].isin", hasItem("US5949181045")));
        mvc.perform(get("/instruments?type=BOND")).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].isin", hasItem("US91282CJL63")))
                .andExpect(jsonPath("$[*].type", not(hasItem("EQUITY"))));
    }

    @Test void rejectsBadInput() throws Exception {
        send(post("/instruments"), EQUITY.replace("INE009A01021", "bad"), null).andExpect(status().isBadRequest());
        send(post("/instruments"), EQUITY.replace("Infosys", " "), null).andExpect(status().isBadRequest());
        send(post("/instruments"), EQUITY.replace("EQUITY", "UNKNOWN"), null).andExpect(status().isBadRequest());
        send(post("/instruments"), EQUITY.replace("INR", "inr"), null).andExpect(status().isBadRequest());
    }

    @Test void unknownIdsReturn404() throws Exception {
        send(put("/instruments/999999"), EQUITY, null).andExpect(status().isNotFound());
        mvc.perform(delete("/instruments/999999")).andExpect(status().isNotFound());
    }
}
