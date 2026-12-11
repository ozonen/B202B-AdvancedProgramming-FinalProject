package chiaroscuro.state;

import chiaroscuro.app.Keyboard;
import chiaroscuro.model.flame.FlameListener;
import chiaroscuro.model.flame.FlameMeter;
import chiaroscuro.model.flame.LightLevel;
import chiaroscuro.model.world.Bearer;
import chiaroscuro.model.world.Room;
import chiaroscuro.view.CandleLight;
import chiaroscuro.view.Hud;
import chiaroscuro.view.Palette;
import chiaroscuro.view.RoomPainter;
import chiaroscuro.view.Shell;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;

public class ExplorationState implements GameState, FlameListener {

    private static final double WHISPER_SECONDS = 2.5;
    private static final double DIAGONAL = Math.sqrt(0.5);

    private static final String[] CHAPEL = {
            "##############DD##############",
            "#............................#",
            "#............................#",
            "#............................#",
            "#............................#",
            "#........##........##........#",
            "#........##........##........#",
            "#............................#",
            "#............................#",
            "D............................D",
            "D............................D",
            "#............................#",
            "#............................#",
            "#........##........##........#",
            "#........##........##........#",
            "#............................#",
            "#............................#",
            "#............................#",
            "#............................#",
            "##############DD##############"
    };

    private final GameStateMachine machine;
    private final FlameMeter flame;
    private final Room room;
    private final Bearer bearer;
    private final CandleLight candleLight;

    private double time = 0;
    private String whisper = "";
    private double whisperTimer = 0;
    private boolean beenHereBefore = false;

    public ExplorationState(GameStateMachine machine, FlameMeter flame) {
        this.machine = machine;
        this.flame = flame;
        room = new Room(CHAPEL);
        bearer = new Bearer(room.getWidth() / 2 - Bearer.SIZE / 2, room.getHeight() / 2 - Bearer.SIZE / 2);
        candleLight = new CandleLight(flame.getFlame());
        flame.addListener(this);
    }

    @Override
    public void enter() {
        if (beenHereBefore) {
            whisper("the halls are quiet again");
        }
        beenHereBefore = true;
    }

    @Override
    public void update(Keyboard keyboard, double seconds) {
        time += seconds;
        whisperTimer = Math.max(0, whisperTimer - seconds);

        double stepX = 0;
        double stepY = 0;
        if (keyboard.isHeld(KeyCode.A) || keyboard.isHeld(KeyCode.LEFT))  { stepX = -1; }
        if (keyboard.isHeld(KeyCode.D) || keyboard.isHeld(KeyCode.RIGHT)) { stepX = 1; }
        if (keyboard.isHeld(KeyCode.W) || keyboard.isHeld(KeyCode.UP))    { stepY = -1; }
        if (keyboard.isHeld(KeyCode.S) || keyboard.isHeld(KeyCode.DOWN))  { stepY = 1; }
        if (stepX != 0 && stepY != 0) {
            stepX *= DIAGONAL;
            stepY *= DIAGONAL;
        }
        bearer.walk(stepX, stepY, seconds, room);

        if (keyboard.wasJustPressed(KeyCode.Q)) { flame.burnDown(); }
        if (keyboard.wasJustPressed(KeyCode.E)) { flame.feed(1); }
        if (keyboard.wasJustPressed(KeyCode.F)) {
            machine.change(new CombatState(machine, flame, this));
        }
    }

    @Override
    public void lightChanged(LightLevel from, LightLevel to) {
        if (to.isDarkerThan(from)) {
            whisper("the dark creeps closer");
        } else {
            whisper("the flame steadies");
        }
    }

    @Override
    public void draw(GraphicsContext gc) {
        RoomPainter.paint(gc, room);
        Shell.paint(gc, bearer.getX(), bearer.getY(), Bearer.SIZE, Bearer.SIZE, "you");
        candleLight.paint(gc, bearer.getCentreX(), bearer.getCentreY(), flame.getFlame(), time);

        Hud.paintFlame(gc, flame);
        if (whisperTimer > 0) {
            gc.setFont(Palette.SMALL);
            gc.setFill(Palette.fade(Palette.BONE, Math.min(1, whisperTimer)));
            gc.fillText(whisper, 16, 56);
        }
        Hud.paintHint(gc, "wasd  walk     q / e  starve or feed     f  test a fight");
    }

    private void whisper(String text) {
        whisper = text;
        whisperTimer = WHISPER_SECONDS;
    }
}