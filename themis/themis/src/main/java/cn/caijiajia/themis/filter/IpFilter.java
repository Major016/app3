package cn.caijiajia.themis.filter;

import cn.caijiajia.themis.application.service.system.context.IpContext;
import cn.caijiajia.themis.application.utils.AddressUtils;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

/**
 * IpFilter
 *
 * @author shijianpeng
 */
@Slf4j
public class IpFilter implements Filter {

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        IpContext.remove();
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        IpContext.set(AddressUtils.getIpAddr(request));
        filterChain.doFilter(servletRequest, servletResponse);
        IpContext.remove();
    }

}
