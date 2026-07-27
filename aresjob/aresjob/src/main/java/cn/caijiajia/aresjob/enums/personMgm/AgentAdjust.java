package cn.caijiajia.aresjob.enums.personMgm;

public enum AgentAdjust {
    REMOVE("REMOVE"),

    ADD("ADD");

    private final String name;

    AgentAdjust(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
