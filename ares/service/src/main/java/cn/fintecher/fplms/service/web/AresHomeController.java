package cn.fintecher.fplms.service.web;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * The type Ares home controller.
 */
@RestController
public class AresHomeController {

    @Value("${ares.proplusTest:default}")
    private String proplusTest;

    /**
     * Get proplus test object.
     *
     * @return the object
     */
    @GetMapping(value = "/home/prop")
    public Object getProplusTest(){
//        HashMap<String, Object> result = Maps.newHashMap();
//        result.put("status","ok");
//        result.put("prop",proplusTest);
        return proplusTest;
    }


    /**
     * Gc.
     */
    @GetMapping(value = "/home/gc")
    public void gc(){
        System.gc();
    }
}
