package dev.lanefield.api.shipments;

import dev.lanefield.api.auth.Account;
import dev.lanefield.api.support.Idempotency;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
public class ShipmentController {
    private final Shipments shipments;
    private final Idempotency idempotency;

    public ShipmentController(Shipments shipments, Idempotency idempotency) {
        this.shipments = shipments;
        this.idempotency = idempotency;
    }

    @PostMapping("/v2/shipments")
    ResponseEntity<Object> create(@AuthenticationPrincipal Account a, @RequestHeader(value = "Idempotency-Key", required = false) String key, @Valid @RequestBody ShipmentCreate body) {
        return idempotency.run(a.id(), key, body, () -> ResponseEntity.status(HttpStatus.CREATED).body(Shipments.v2(shipments.create(a.id(), body))));
    }

    @GetMapping("/v2/shipments")
    Map<String, Object> list(@AuthenticationPrincipal Account a,
                             @RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit,
                             @RequestParam(name = "starting_after", required = false) @jakarta.validation.constraints.Pattern(regexp = "^shp_[A-Za-z0-9]{1,40}$") String startingAfter,
                             @RequestParam(required = false) @jakarta.validation.constraints.Pattern(regexp = "^(created|picked_up|in_transit|out_for_delivery|delivered|cancelled)$") String status) {
        return shipments.list(a.id(), limit, startingAfter, status);
    }

    @GetMapping("/v2/shipments/{id}")
    Map<String, Object> get(@AuthenticationPrincipal Account a, @PathVariable String id) {
        return Shipments.v2(shipments.get(a.id(), id));
    }

    @PostMapping("/v2/shipments/{id}/cancel")
    ResponseEntity<Object> cancel(@AuthenticationPrincipal Account a, @PathVariable String id, @RequestHeader(value = "Idempotency-Key", required = false) String key) {
        return idempotency.run(a.id(), key, Map.of("cancel", id), () -> ResponseEntity.ok(Shipments.v2(shipments.cancel(a.id(), id))));
    }

    @GetMapping("/v1/shipments/{id}")
    Map<String, Object> getV1(@AuthenticationPrincipal Account a, @PathVariable String id) {
        return Shipments.v1(shipments.get(a.id(), id));
    }
}
