package gov.hhs.gsrs.clinicaltrial;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class FaviconController {

    @GetMapping("favicon.ico")
    @ResponseBody
    public void disableFavicon() {
        // Method is void to return an empty response, preventing a 404 error
    }
}
