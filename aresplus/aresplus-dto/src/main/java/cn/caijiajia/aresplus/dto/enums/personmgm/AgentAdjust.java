package cn.caijiajia.aresplus.dto.enums.personmgm;

public enum AgentAdjust {
    REMOVE("REMOVE", "坐席号移除"),

    ADD("ADD", "坐席号分配");

    private final String name;
    private final String desc;

    AgentAdjust(String name, String desc) {
        this.name = name;
        this.desc = desc;
    }


    public String getName() {
        return name;
    }

    public String getDesc() {
        return desc;
    }

    public static String findDesc(String name){
        for (AgentAdjust value : AgentAdjust.values()) {
            if(value.getName().equals(name)){
                return value.getDesc();
            }
        }
        return null;
    }
}
