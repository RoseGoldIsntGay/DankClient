package rosegold.dankclient.object;

abstract public class Macro {
    protected boolean enabled = false;

    public boolean isEnabled() {
        return enabled;
    }

    public void switchEnabled() {
        enabled = !enabled;
        resetState();
    }

    public void stop() {
        enabled = false;
        resetState();
    }
    public void start() {
        enabled = true;
        resetState();
    }

    abstract protected void resetState();
}
