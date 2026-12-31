package net.ccbluex.gametest.plugin.anticheat;

import ac.intave.access.IntaveAccessor;
import ac.intave.access.event.EventHandler;
import ac.intave.access.event.EventPriority;
import ac.intave.access.event.IntaveViolationEvent;

/** Intave's violations. Only loaded when Intave is installed. */
final class IntaveProbe {

    private final Probe probe;

    private IntaveProbe(Probe probe) {
        this.probe = probe;
    }

    static Runnable start(Probe probe) {
        var listener = new IntaveProbe(probe);
        IntaveAccessor.unsafeAccess().events().register(listener);
        return () -> IntaveAccessor.access().ifPresent(access -> access.events().unregister(listener));
    }

    // Intave raises it on network threads as well
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onViolation(IntaveViolationEvent event) {
        var level = event.violationLevelAfterViolation();
        // Intave notes some things without counting them, such as a client that stalls while loading
        if (level <= 0) {
            return;
        }
        probe.flag(Anticheat.INTAVE, event.playerId(), event.checkName(), level, event.message(), event.details());
    }

}
