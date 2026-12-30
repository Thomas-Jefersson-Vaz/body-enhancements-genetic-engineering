package com.mikrolabs.geneticengineering.core;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;
import org.junit.jupiter.api.Test;

class CoreTest {
    @Test void tierOneNeedsNoMatrix() {
        assertTrue(Balance.canProcess(0, 1));
        assertFalse(Balance.canProcess(0, 2));
        assertTrue(Balance.canProcess(5, 6));
    }

    @Test void energyCurve() {
        assertEquals(2_000, Balance.energy(1));
        assertEquals(2_048_000, Balance.energy(6));
        assertEquals(250, Balance.extractionEnergy(1));
        for (int t = 1; t <= 6; t++)
            assertTrue(Balance.energyCapacity(t - 1) >= Balance.energy(t), "buffer must hold one tier " + t + " operation");
    }

    @Test void potencyIsCappedAndDeterministic() {
        assertEquals(1, Balance.potency(0, 1));
        assertEquals(2, Balance.potency(2, 1));
        assertEquals(3, Balance.potency(6, 1));
        assertEquals(1, Balance.potency(6, 6));
    }

    @Test void promotersAndGraftsChangeLoad() {
        assertEquals(20, Balance.load(20, 1, Promoter.CONSTITUTIVE, false));
        assertEquals(12, Balance.load(20, 1, Promoter.FALLING, false));
        assertEquals(25, Balance.load(20, 1, Promoter.CONSTITUTIVE, true));
        assertEquals(30, Balance.load(20, 3, Promoter.CONSTITUTIVE, false));
    }

    @Test void rejectionStages() {
        assertEquals(0, Balance.rejectionStage(100, 100));
        assertEquals(1, Balance.rejectionStage(101, 100));
        assertEquals(2, Balance.rejectionStage(130, 100));
        assertEquals(3, Balance.rejectionStage(151, 100));
    }

    @Test void deNovoIsDefinedByComposition() {
        Map<Amino, Integer> mix = Map.of(Amino.STRUCTURAL, 8, Amino.ORGANIC, 8, Amino.VOLATILE, 8);
        assertTrue(DeNovo.isViable(mix));
        assertTrue(DeNovo.isHarmonic(mix));
        assertEquals(2, DeNovo.tier(mix));
        assertEquals("S8-O8-V8", DeNovo.signature(mix));
        assertEquals(2.0, DeNovo.traits(mix).get(DeNovo.Trait.ARMOR), 1e-9);
        assertFalse(DeNovo.isViable(Map.of(Amino.ORGANIC, 64)));
    }

    @Test void pointsAreClampedAndStellarAmplifies() {
        Map<Amino, Integer> mix = Map.of(Amino.STRUCTURAL, 64, Amino.STELLAR, 64);
        assertEquals(8.0, DeNovo.traits(mix).get(DeNovo.Trait.ARMOR), 1e-9);
        assertEquals(4, DeNovo.tier(mix));
    }
}
