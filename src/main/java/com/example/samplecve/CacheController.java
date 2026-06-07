package com.example.samplecve;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import org.eclipse.jetty.util.B64Code;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheManager;
import net.sf.ehcache.Element;

@RestController
public class CacheController {

	private final CacheManager cacheManager = CacheManager.create();

	@GetMapping("/")
	public Map<String, String> home() {
		Map<String, String> response = new HashMap<>();
		response.put("status", "ok");
		response.put("message", "Spring Boot app with Ehcache 2.10.9.2");
		return response;
	}

	@GetMapping("/cache-test")
	public Map<String, String> cacheTest(@RequestParam(defaultValue = "hello") String value) {
		String cacheName = "demoCache";

		if (!cacheManager.cacheExists(cacheName)) {
			cacheManager.addCache(cacheName);
		}

		Cache cache = cacheManager.getCache(cacheName);
		cache.put(new Element("key", value));

		Element cached = cache.get("key");
		String cachedValue = cached != null ? String.valueOf(cached.getObjectValue()) : "null";

		Map<String, String> response = new HashMap<>();
		response.put("ehcacheVersion", CacheManager.class.getPackage().getImplementationVersion());
		response.put("cachedValue", cachedValue);
		return response;
	}

	@GetMapping("/jetty-b64-test")
	public Map<String, String> jettyB64Test(@RequestParam(defaultValue = "hello-world") String value) {
		Map<String, String> response = new HashMap<>();

		try {
			Class<?> b64CodeClass = Class.forName("org.eclipse.jetty.util.B64Code");
			Method method = b64CodeClass.getMethod("encode", String.class);
			Object encoded = method.invoke(null, value);

			response.put("classFound", "true");
			response.put("className", b64CodeClass.getName());
			response.put("input", value);
			response.put("encoded", String.valueOf(encoded));
		} catch (ClassNotFoundException e) {
			response.put("classFound", "false");
			response.put("error", "org.eclipse.jetty.util.B64Code not reachable on application classpath");
		} catch (NoSuchMethodException e) {
			response.put("classFound", "true");
			response.put("error", "B64Code class found, but encode(String) method was not available");
		} catch (Exception e) {
			response.put("classFound", "true");
			response.put("error", e.getClass().getSimpleName() + ": " + e.getMessage());
		}

		return response;
	}

	@GetMapping("/jetty-b64-test-import")
	public Map<String, String> jettyB64Test2(@RequestParam(defaultValue = "hello-world") String value) {
		Map<String, String> response = new HashMap<>();

		Object encoded = B64Code.encode(value);
		response.put("classFound", "true");
		response.put("input", value);
		response.put("encoded", String.valueOf(encoded));

		return response;
	}
}
