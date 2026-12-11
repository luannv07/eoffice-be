package vn.edu.epu.eoffice_be.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class StrictTransportSecurityFilterTest {

	private final StrictTransportSecurityFilter filter = new StrictTransportSecurityFilter();

	private MockHttpServletResponse runFilter(MockHttpServletRequest request) throws ServletException, IOException {
		MockHttpServletResponse response = new MockHttpServletResponse();
		AtomicInteger chainCallCount = new AtomicInteger(0);
		FilterChain chain = new FilterChain() {
			@Override
			public void doFilter(ServletRequest req, ServletResponse res) {
				chainCallCount.incrementAndGet();
			}
		};
		filter.doFilter(request, response, chain);
		assertEquals(1, chainCallCount.get(), "FilterChain.doFilter should be called exactly once");
		return response;
	}

	@Test
	void shouldSetHstsHeaderForDirectTlsRequests() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/documents");
		request.setSecure(true);
		assertEquals(StrictTransportSecurityFilter.HSTS_HEADER_VALUE,
				runFilter(request).getHeader("Strict-Transport-Security"));
	}

	@Test
	void shouldSetHstsHeaderWhenTlsTerminatedAtProxy() throws Exception {
		// Heroku router / Cloudflare terminate TLS and forward plain HTTP with
		// X-Forwarded-Proto: https; the context-root redirect flagged by ZAP
		// takes this path.
		MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1");
		request.addHeader("X-Forwarded-Proto", "https");
		assertEquals(StrictTransportSecurityFilter.HSTS_HEADER_VALUE,
				runFilter(request).getHeader("Strict-Transport-Security"));
	}

	@Test
	void shouldNotSetHstsHeaderForPlainHttpRequests() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/documents");
		request.setSecure(false);
		request.addHeader("X-Forwarded-Proto", "http");
		assertNull(runFilter(request).getHeader("Strict-Transport-Security"));
	}

	@Test
	void shouldNotFilterErrorDispatch() {
		assertFalse(filter.shouldNotFilterErrorDispatch(),
				"HSTS should also be written on ERROR dispatches (e.g. /error)");
	}
}
