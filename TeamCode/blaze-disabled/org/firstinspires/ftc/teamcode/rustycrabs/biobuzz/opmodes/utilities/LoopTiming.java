package org.firstinspires.ftc.teamcode.rustycrabs.biobuzz.opmodes.utilities;

import dev.nextftc.hardware.lynx.NextLynxModule;
import dev.nextftc.robot.opmode.BlazeBulkReadHook;
import dev.nextftc.robot.opmode.BlazeOpMode;
import dev.nextftc.robot.NextRobot;
import dev.nextftc.robot.opmode.NextUtility;

/**
 * Bare loop-timing probe: no mechanisms, no hardware reads, minimal
 * telemetry. Measures the framework floor (NextFTC + Blaze + Panels +
 * telemetry backends). Run twice back-to-back; compare second run.
 */
@NextUtility(name = "Loop Timing", description = "Framework loop-time floor probe")
public class LoopTiming extends BlazeOpMode {

    private long lastLoopNs = 0;
    private double loopMsAvg = 0, loopMsMax = 0;
    private int loopCount = 0;
    private volatile long bulkCount = 0;
    private long lastBulkCount = 0, lastBulkTimeMs = 0;
    private double bulkHz = 0;

    public LoopTiming() {
        super(new NextRobot() {},
                new BlazeBulkReadHook(NextLynxModule.Type.CONTROL_HUB, false));
    }

    @Override
    public void onControlHubBulkData() {
        bulkCount++;
    }

    @Override
    public void periodic() {
        long nowNs = System.nanoTime();
        if (lastLoopNs != 0) {
            double ms = (nowNs - lastLoopNs) / 1e6;
            loopMsAvg = loopMsAvg == 0 ? ms : 0.95 * loopMsAvg + 0.05 * ms;
            loopMsMax = Math.max(loopMsMax * 0.999, ms);
        }
        lastLoopNs = nowNs;

        if (++loopCount % 20 == 0) {
            long nowMs = System.currentTimeMillis();
            if (lastBulkTimeMs != 0 && nowMs > lastBulkTimeMs) {
                bulkHz = (bulkCount - lastBulkCount) * 1000.0
                        / (nowMs - lastBulkTimeMs);
            }
            lastBulkCount = bulkCount;
            lastBulkTimeMs = nowMs;
            telemetry.addData("loop ms avg/max", "%.2f / %.2f", loopMsAvg, loopMsMax);
            telemetry.addData("bulk data Hz", "%.0f", bulkHz);
            telemetry.addData("loops", loopCount);
            telemetry.update();
        }
    }
}
