package cn.caijiajia.collection.bo;

public class ContentBuilder {
    private StringBuilder stringBuilder;

    public ContentBuilder() {
        this.stringBuilder = new StringBuilder("");
    }

    public ContentBuilder(String str) {
        this.stringBuilder = new StringBuilder(str);
    }

    public ContentBuilder(StringBuilder stringBuilder) {
        this.stringBuilder = stringBuilder;
    }

    public ContentBuilder appendWithComma(Object obj) {
        return this.appendWithComma(String.valueOf(obj));
    }

    public ContentBuilder appendWithComma(String str) {
        this.stringBuilder.append(str).append(",");
        return this;
    }

    public ContentBuilder append(String str) {
        this.stringBuilder.append(str);
        return this;
    }

    public String toString() {
        return stringBuilder.toString();
    }
}
