package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;

/**
 * NeoForge 兼容层：在读取鼠标灵敏度与电影模式取值后、计算之前触发的事件。
 */
public class CalculatePlayerTurnEvent extends Event {
    private double mouseSensitivity;
    private boolean cinematicCameraEnabled;

    public CalculatePlayerTurnEvent(double mouseSensitivity, boolean cinematicCameraEnabled) {
        setMouseSensitivity(mouseSensitivity);
        setCinematicCameraEnabled(cinematicCameraEnabled);
    }

    /** {@return 原始的鼠标灵敏度值} */
    public double getMouseSensitivity() {
        return mouseSensitivity;
    }

    /** 设置鼠标灵敏度值。 */
    public void setMouseSensitivity(double mouseSensitivity) {
        this.mouseSensitivity = mouseSensitivity;
    }

    /** {@return 电影模式（平滑相机）是否启用} */
    public boolean getCinematicCameraEnabled() {
        return cinematicCameraEnabled;
    }

    /** 设置电影模式是否启用。 */
    public void setCinematicCameraEnabled(boolean cinematicCameraEnabled) {
        this.cinematicCameraEnabled = cinematicCameraEnabled;
    }
}
