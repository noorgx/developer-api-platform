package dev.lanefield.api.shipments;

import dev.lanefield.api.support.Text;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

/** Request body of POST /v2/shipments (contracts/openapi.yaml: ShipmentCreate). */
public record ShipmentCreate(
        @Text(max = 64) String reference,
        @NotNull @Valid Address origin,
        @NotNull @Valid Address destination,
        @NotNull @Valid Weight weight) {

    public record Address(
            @Text(max = 100) String name,
            @Text(max = 200) String line1,
            @Text(max = 100) String city,
            @Text(min = 2, max = 12) String postal_code,
            @NotNull @Pattern(regexp = "^[A-Z]{2}$") String country) {}

    public record Weight(@Positive @DecimalMax("1000000") double value, @NotNull @Pattern(regexp = "^(g|kg|lb)$") String unit) {}
}
