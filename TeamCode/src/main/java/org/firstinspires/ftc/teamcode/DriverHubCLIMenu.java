package org.firstinspires.ftc.teamcode;

public class DriverHubCLIMenu {
    public enum MenuType {
        CHOICES,
        INTEGER
    }
    private MenuType type = MenuType.CHOICES;
    public String caption;
    public String[] choices;
    public int min, max;
    private int selectedIndex;
    public int confirmed;
    private DriverHubCLIMenu (Builder builder) {
        this.type = builder.type;
        this.caption = builder.caption;
        this.choices = builder.choices;
        this.min = builder.min;
        this.max = builder.max;
        selectedIndex = 0;
    }

    public static class Builder {
        private MenuType type;
        private String caption = "";
        private String[] choices;
        private int min, max;

        public Builder caption(String caption) {
            this.caption = caption;
            return this;
        }
        public Builder choices(String... choices) {
            this.choices = choices;
            this.min = 0;
            this.max = choices.length-1;
            this.type = MenuType.CHOICES;
            return this;
        }
        public Builder range(int min, int max) {
            this.min = min;
            this.max = max;
            this.type = MenuType.INTEGER;
            return this;
        }
        public DriverHubCLIMenu build() {
            return new DriverHubCLIMenu(this);
        }
    }

    public String[] getTelemetry() {
        String[] result = new String[1];

        if (type == MenuType.CHOICES) {
            result = new String[choices.length + 1];
            for (int i = 0; i < choices.length; i++) {
                result[i + 1] = (i == selectedIndex)
                        ? String.format("--> %s", choices[i])
                        : choices[i];
            }
        } else if (type == MenuType.INTEGER) {
            result = new String[2];
            result[1] = String.valueOf(selectedIndex);
        }

        result[0] = caption;

        return result;
    }

    public void shiftSelection(int step) {
        if (type == MenuType.INTEGER) step = -step;
        selectedIndex = (selectedIndex - min + step + max + 1) % (max + 1) + min;
    }
    public void selectNext() {
        shiftSelection(1);
    }
    public void selectPrevious() {
        shiftSelection(-1);
    }

    public void confirm() {
        confirmed = selectedIndex;
    }
}
