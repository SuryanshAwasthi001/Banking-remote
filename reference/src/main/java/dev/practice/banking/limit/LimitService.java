package dev.practice.banking.limit;

import dev.practice.banking.common.Problems.Missing;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class LimitService {
    private final LimitRepository requests;

    public LimitService(LimitRepository requests) { this.requests = requests; }

    @Transactional
    public LimitView submit(LimitInput body, String maker) {
        return LimitView.of(requests.save(new LimitRequest(body, maker)));
    }

    public LimitView get(long id) { return LimitView.of(find(id)); }

    public List<LimitView> list(LimitRequest.Status status) {
        return requests.findByStatusOrderByIdAsc(status).stream().map(LimitView::of).toList();
    }

    @Transactional
    public LimitView decide(long id, LimitRequest.Decision decision, String checker) {
        var request = find(id);
        request.decide(decision, checker);
        return LimitView.of(request);
    }

    private LimitRequest find(long id) {
        return requests.findById(id).orElseThrow(() -> new Missing("Limit request " + id + " was not found."));
    }
}
