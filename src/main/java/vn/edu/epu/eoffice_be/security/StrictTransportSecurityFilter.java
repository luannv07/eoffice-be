package vn.edu.epu.eoffice_be.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Locale;

/**
 * Guarantees the Strict-Transport-Security header is present on HTTPS
 * responses, including responses that never reach Spring Security's
 * HeaderWriterFilter (for example the servlet container's context-root
 * redirect, which OWASP ZAP flagged as "Strict-Transport-Security Header
 * Not Set" on the context root while API endpoints were already covered).
 *
 * <p>Spring Security's built-in HSTS writer only writes the header when the
 * (forwarded) request is secure. Behind a TLS-terminating proxy this filter
 * applies the same rule using X-Forwarded-Proto, so plain-HTTP local
 * development responses stay untouched. The value deliberately matches the
 * {@code httpStrictTransportSecurity} configuration in SecurityConfig; the
 * header is set (not added), so a later Spring Security writer overwrites
 * it with the identical value instead of duplicating it.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 3)
public class StrictTransportSecurityFilter extends OncePerRequestFilter {

	static final String HSTS_HEADER_VALUE = "max-age=31536000; includeSubDomains";

	@Override
	protected boolean shouldNotFilterErrorDispatch() {
		return false;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		if (isSecureRequest(request)) {
			response.setHeader("Strict-Transport-Security", HSTS_HEADER_VALUE);
		}
		filterChain.doFilter(request, response);
	}

	static boolean isSecureRequest(HttpServletRequest request) {
		if (request.isSecure()) {
			return true;
		}
		String forwardedProto = request.getHeader("X-Forwarded-Proto");
		if (forwardedProto == null) {
			return false;
		}
		String firstProto = forwardedProto.split(",")[0].trim();
		return "https".equals(firstProto.toLowerCase(Locale.ROOT));
	}
}
