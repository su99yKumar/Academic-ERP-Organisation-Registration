package edu.erp.organisation.config;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
@Component
public class RequestSizeFilter extends OncePerRequestFilter {
    @Override protected boolean shouldNotFilter(HttpServletRequest request){return !request.getRequestURI().startsWith("/api/");}
    @Override protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain)throws ServletException,IOException{
        if(request.getContentLengthLong()>16384){response.setStatus(413);response.setContentType("application/json");response.getWriter().write("{\"status\":413,\"message\":\"Request exceeds 16 KB.\",\"fieldErrors\":{}}");return;}
        chain.doFilter(request,response);
    }
}
