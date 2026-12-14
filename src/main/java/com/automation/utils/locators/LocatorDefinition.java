package com.automation.utils.locators;

import org.openqa.selenium.By;

import java.util.List;

/** Explicit, reviewed alternative selectors for the same target. */
public record LocatorDefinition(By primary, List<By> alternatives) {
    public LocatorDefinition {
        alternatives = List.copyOf(alternatives);
    }

    public By[] fallback() {
        return alternatives.toArray(By[]::new);
    }
}
