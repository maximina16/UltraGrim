package ac.grim.grimac.checks.impl.sprint;

import ac.grim.grimac.api.storage.verbose.Verbose;
import ac.grim.grimac.checks.Check;
import ac.grim.grimac.checks.CheckData;
import ac.grim.grimac.checks.type.PostPredictionCheck;
import ac.grim.grimac.player.GrimPlayer;
import ac.grim.grimac.utils.anticheat.update.PredictionComplete;
import com.github.retrooper.packetevents.protocol.attribute.Attributes;
import com.github.retrooper.packetevents.protocol.entity.type.EntityTypes;

@CheckData(name = "SprintA", stableKey = "grim.sprint.hunger", description = "Sprinting with too low hunger", setback = 4)
public class SprintA extends Check implements PostPredictionCheck {
    private static final Verbose V = Verbose.of("hunger={uint}");

    public SprintA(GrimPlayer player) {
        super(player);
    }

    @Override
    public void onPredictionComplete(PredictionComplete predictionComplete) {
        if (!predictionComplete.isChecked()) return;

        // Players can sprint if they're able to fly
        // Players can also sprint if they are on a camel, regardless of their hunger level
        if (player.canFly || EntityTypes.isTypeInstanceOf(player.getVehicleType(), EntityTypes.CAMEL)) return;

        if (player.food <= 6.0F) {
            if (player.isSprinting) {
                // 1.21.4+ / 26.3 clients can keep PlayerInput.sprint=true when pressing Ctrl while walking at normal speed;
                // ignore when horizontal displacement does not exceed normal walking speed.
                double horizontalSpeed = Math.hypot(player.actualMovement.getX(), player.actualMovement.getZ());
                double walkSpeed = player.compensatedEntities.self.getAttributeValue(Attributes.MOVEMENT_SPEED);
                if (horizontalSpeed <= walkSpeed * 2.45) {
                    reward();
                    return;
                }
                if (flag(V.write(verbose()).uint(player.food))) {
                    if (shouldModifyPackets()) {
                        player.onPacketCancel();
                    }
                    setbackIfAboveSetbackVL();
                }
            } else {
                reward();
            }
        }
    }
}
