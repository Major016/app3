package cn.caijiajia.aresplus.dto.enums.loancore;

public enum TermStatusEnum {
    U("U"),
    O("O"),
    C("C"),
    X("X"),
    S("S"),
    A("A"),
    R("R");

    private String termStatus;

    private TermStatusEnum(String termStatus) {
        this.termStatus = termStatus;
    }

    public String getTermStatus() {
        return this.termStatus;
    }
}
