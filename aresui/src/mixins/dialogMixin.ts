import { Vue, Component, Emit, Prop, Watch } from 'vue-property-decorator';
@Component

export default class DoalogMixin extends Vue {
    @Prop({ type: Boolean, required:true, default: false })
    public value

    public show: boolean = false;
    @Watch('value') 
    public setValue () {
        this.show = this.value
    }
    @Emit("input")
    public EmitInput (value) {
        return value
    }
    @Watch('show')
    public emitShow () {
        if (!this.show) {
            this.dialogClose()
        }
        this.EmitInput(this.show)
    }

    public dialogClose() {

    }
}