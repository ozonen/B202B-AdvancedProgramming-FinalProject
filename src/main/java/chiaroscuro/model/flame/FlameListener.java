package chiaroscuro.model.flame;

public interface FlameListener {

    void lightChanged(LightLevel from, LightLevel to);
}