package de.enflexit.oidc.httpCallback;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

//import de.enflexit.awb.core.jade.PortChecker;
import de.enflexit.oidc.OIDCCallbackListener;
import de.enflexit.oidc.httpCallback.PropertyContentProvider.FileToProvide;

/**
 * This class provides a simple HTTP server to listen for callbacks from the OIDC provider.
 * @author Nils Loose - SOFTEC - Paluno - University of Duisburg-Essen
 */
public class OIDCCallbackHTTPServer {
	
	private static final String CALLBACK_ENDPOINT = "/oauth/callback/";
//	private static final int DEFAULT_PORT = 8888;
	
	private int port;
	private String callbackEndpoint;
	
	private OIDCCallbackListener callbackListener;
	
	private HttpServer httpServer;
	
	private volatile boolean stopServer;
	
	private PropertyContentProvider propertyContentProvider;
	
	private HashMap<String, String> supportedMimeTypes;

	/**
	 * Instantiates a new OIDC callback HTTP server.
	 *
	 * @param port the port
	 * @param callbackEndpoint the callback endpoint
	 * @param callbackListener the callback listener
	 */
	public OIDCCallbackHTTPServer(int port, String callbackEndpoint, OIDCCallbackListener callbackListener) {
		this.port = port;
		this.callbackEndpoint = CALLBACK_ENDPOINT;
		this.callbackListener = callbackListener;
	}

	/**
	 * Gets the HTTP server.
	 * @return the HTTP server
	 */
	private HttpServer getHttpServer() {
		if (httpServer==null) {
			try {
				httpServer = HttpServer.create(new InetSocketAddress(this.port), 0);
				httpServer.createContext(this.callbackEndpoint, new HttpHandler() {

					@Override
					public void handle(HttpExchange exchange) throws IOException {
						
						String wholeUrlPath = exchange.getRequestURI().getPath();
						String filePath;
						if (wholeUrlPath.endsWith("/")) {
							URI callbackURI;
							try {
								callbackURI = createAbsoluteCallbackURI(exchange);
							} catch (Exception e) {
								sendResponse(exchange, 400, "Invalid callback request");
								return;
							}
							filePath = FileToProvide.LOGIN_SUCCESS_HTML.toString();
							OIDCCallbackHTTPServer.this.handleCallback(callbackURI);
						} else {
				        	filePath = wholeUrlPath.substring(CALLBACK_ENDPOINT.length());
				        }
						
						File file = PathHandling.getPropertiesPath(true).resolve(filePath).toFile();
						
						if (file!=null && file.exists()==true) {
							FileInputStream fis = new FileInputStream(file);
							exchange.getResponseHeaders().set("Content-Type", OIDCCallbackHTTPServer.this.getMimeTypeForFile(file.getName()));
							exchange.sendResponseHeaders(200, file.length());
							
							OutputStream os = exchange.getResponseBody();
							
							byte[] buf = new byte[4096];
							int n;
							while ((n = fis.read(buf)) >= 0) {
								os.write(buf, 0, n);
							}
							os.close();
							fis.close();
						} else {
							System.err.println("[" + this.getClass().getSimpleName() + "] File not found!");
							OIDCCallbackHTTPServer.this.sendFileNotFound(exchange);
						}

						OIDCCallbackHTTPServer.this.stopServer = true;
					}
					
				});
				
			} catch (IOException e) {
				System.err.println("Could not start OIDC callback HTTP server on port " + this.port);
				e.printStackTrace();
			}
		}
		return httpServer;
	}
	
	private void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
		byte[] content = response.getBytes(StandardCharsets.UTF_8);
		exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
		exchange.getResponseHeaders().set("Cache-Control", "no-store");
		exchange.sendResponseHeaders(statusCode, content.length);
		try (OutputStream os = exchange.getResponseBody()) {
			os.write(content);
		}
	}
	
	private void sendFileNotFound(HttpExchange exchange) throws IOException {
		
		exchange.getResponseHeaders().set("Content-Type", "text/plain");
		String response = "HTTP Error 404 - File not found";
		exchange.sendResponseHeaders(404, response.length());
		
		OutputStream os = exchange.getResponseBody();
		os.write(response.getBytes());
		os.close();
	}
	
	private void handleCallback(URI callbackURI) {
		this.callbackListener.callbackReceived(callbackURI);
	}
	
	/**
	 * Makes sure the callback page is available. If the server is started from a jar bundle, it is copied to the application's properties folder.
	 */
	private void prepareCallbackPage() {
		for (FileToProvide fileToProvide : FileToProvide.values()) {
			this.getPropertyContentProvider().checkAndProvidePropertyContent(fileToProvide, false);
		}
	}
	
	/**
	 * If the files for the page were extracted from the bundle, this method deletes the extracted files and the containing folder.
	 */
	private void disposeCallbackPage() {
		for (FileToProvide fileToProvide : FileToProvide.values()) {
			this.getPropertyContentProvider().deleteIfFromBundle(fileToProvide, true);
		}
	}
	
	/**
	 * Gets the property content provider.
	 *
	 * @return the property content provider
	 */
	private PropertyContentProvider getPropertyContentProvider() {
		if (propertyContentProvider==null) {
			File propFile = PathHandling.getPropertiesPath(true).toFile();
			propertyContentProvider = new PropertyContentProvider(propFile);
		}
		return propertyContentProvider;
	}
	
	/**
	 * Starts the server in a separate thread.
	 */
	public void startInThread() {
		
		new Thread(new Runnable() {
			@Override
			public void run() {
				OIDCCallbackHTTPServer.this.start();
			}
		}, OIDCCallbackHTTPServer.class.getSimpleName() + "-Thread").start();
	}
	
	/**
	 * Starts the sever.
	 */
	private void start() {
		this.prepareCallbackPage();
		HttpServer httpServer = OIDCCallbackHTTPServer.this.getHttpServer();
		if (httpServer!=null) {
			httpServer.start();
			
			// --- Wait till the callback has been processed
			while(OIDCCallbackHTTPServer.this.stopServer==false) {
				try {
					Thread.sleep(1000);
				} catch (InterruptedException e) {
				}
			}
			
			httpServer.stop(60);
			this.disposeCallbackPage();
		}
	}
	
	/**
	 * Stop the server.
	 */
	public void stop() {
		this.stopServer = true;
	}
	
	/**
	 * Gets the mime type for the provided file, if supported.
	 * @param fileName the file name
	 * @return the mime type, "text/plain" if unknown or not supported.
	 */
	private String getMimeTypeForFile(String fileName) {
		String suffix = fileName.substring(fileName.lastIndexOf('.'));
		String mimeType = this.getSupportedMimeTypes().get(suffix);
		if (mimeType==null) {
			// --- Fallback -----------------------------------------
			mimeType = "text/plain";
		}
		
		return mimeType;
	}
	
	/**
	 * Gets the supported mime types by the corresponding file suffix.
	 * @return the supported mime types
	 */
	private HashMap<String, String> getSupportedMimeTypes() {
		if (supportedMimeTypes==null) {
			supportedMimeTypes = new HashMap<String, String>();
			supportedMimeTypes.put(".html", "text/html");
			supportedMimeTypes.put(".png", "image/png");
			supportedMimeTypes.put(".jpg", "image/jpeg");
		}
		return supportedMimeTypes;
	}
	
	private URI createAbsoluteCallbackURI(HttpExchange exchange) throws URISyntaxException {

		URI requestURI = exchange.getRequestURI();

		// --- Only accept the configured callback endpoint ---------
		if (requestURI.getPath().equals(CALLBACK_ENDPOINT)==false) {
			throw new URISyntaxException(requestURI.toString(), "Invalid callback path");
		}

		// --- Only accept GET requests -----------------------------
		if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
			throw new URISyntaxException(requestURI.toString(), "Invalid HTTP method");
		}

		// --- Construct the absolute callback URI ------------------
		String rawQuery = requestURI.getRawQuery();
		if (rawQuery == null || rawQuery.isEmpty()) {
			throw new URISyntaxException(requestURI.toString(), "Missing callback parameters");
		}
		return URI.create(this.getCallbackBaseURL() + "?" + rawQuery);
	}

	/**
	 * Gets the callback base URL.
	 * @return the callback base URL
	 */
	private String getCallbackBaseURL() {
		return "http://localhost:" + this.port + CALLBACK_ENDPOINT;
	}
	
}
