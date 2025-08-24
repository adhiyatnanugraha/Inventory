package com.sayurbox.backend.config;

import static com.sayurbox.backend.util.Constants.MESSAGE_SESSIONID_NOT_FOUND;
import static com.sayurbox.backend.util.Constants.MESSAGE_SESSIONID_EXPIRED;
import static com.sayurbox.backend.util.Constants.SESSION_ID;
import static com.sayurbox.backend.util.Constants.USER_EMAIL;
import static com.sayurbox.backend.util.Constants.USER_ROLE;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.http.HttpStatus;
import org.springframework.web.filter.OncePerRequestFilter;

import com.sayurbox.backend.service.OssService;
import com.sayurbox.backend.service.UserSessionServiceV2;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Data
@EqualsAndHashCode(callSuper = false)
@AllArgsConstructor
@Slf4j
public class SessionValidationFilter extends OncePerRequestFilter {

    private UserSessionServiceV2 userSessionService;

    private OssService ossService;

    @Override
    protected void doFilterInternal(final HttpServletRequest request, final HttpServletResponse response,
                                    final FilterChain chain) throws java.io.IOException, ServletException {
        try {
            String sessionId = request.getHeader(SESSION_ID);

            if (!StringUtils.isEmpty(sessionId)) {
                if (!setUserInfoInThreadContext(sessionId, response))
                    return;
            } else {
                log.error(MESSAGE_SESSIONID_NOT_FOUND);
                response.sendError(HttpStatus.UNAUTHORIZED.value(), MESSAGE_SESSIONID_NOT_FOUND);
                return;
            }
            chain.doFilter(request, response);
        } catch (Exception e) {
            log.error("Exception while validating session id", e);
            response.sendError(HttpStatus.BAD_REQUEST.value(), MESSAGE_SESSIONID_NOT_FOUND);
        }
    }

    private boolean setUserInfoInThreadContext(String sessionId, HttpServletResponse response) throws IOException {
        if (Boolean.FALSE.equals(userSessionService.checkUserSession(sessionId))) {
            log.error(MESSAGE_SESSIONID_EXPIRED);
            response.sendError(HttpStatus.UNAUTHORIZED.value(), MESSAGE_SESSIONID_EXPIRED);
            return false;
        }

        var userInfo = userSessionService.getUserInfoForSession(sessionId);
        log.info("UserInfo : {}", userInfo);
        if (userInfo == null) {
            log.error(MESSAGE_SESSIONID_EXPIRED);
            response.sendError(HttpStatus.UNAUTHORIZED.value(), MESSAGE_SESSIONID_EXPIRED);
            return false;
        }
        ThreadContext.put(SESSION_ID, sessionId);
        ThreadContext.put(USER_EMAIL, userInfo.getEmail());
        ThreadContext.put(USER_ROLE, userInfo.getRole());

        return true;
    }
}