package com.suranjit.spotify.mock;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;

import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

/**
 * Base class for mock tests. Starts a local WireMock server and points the
 * framework at it, so these tests never call the real Spotify API.
 * Run these tests in their own Maven run (testng-mock.xml), never together
 * with the live suite, because they change system properties.
 */
public abstract class MockBaseTest {

    protected static final String MOCK_TOKEN = "mock-access-token";

    protected WireMockServer wireMock;

    @BeforeClass(alwaysRun = true)
    public void startWireMock() {
        // Port 0 = pick any free port, so it never clashes with something else on the machine
        wireMock = new WireMockServer(wireMockConfig().dynamicPort());
        wireMock.start();
        String mockUrl = "http://localhost:" + wireMock.port();

        // ConfigLoader checks system properties first, so the existing code now calls WireMock
        System.setProperty("BASE_URI", mockUrl);
        System.setProperty("ACCOUNT_BASE_URI", mockUrl);

        // Fake credentials: the mock run never needs real Spotify secrets
        System.setProperty("CLIENT_ID", "mock-client-id");
        System.setProperty("CLIENT_SECRET", "mock-client-secret");
        System.setProperty("REFRESH_TOKEN", "mock-refresh-token");
        System.setProperty("USER_ID", "mock-user");
    }

    @BeforeMethod(alwaysRun = true)
    public void resetStubs() {
        // Every test starts with a clean server, so one test's stubs can't affect another
        wireMock.resetAll();

        // Answer TokenManager's token request with a fake token
        wireMock.stubFor(post(urlPathEqualTo("/api/token"))
                .willReturn(okJson("""
                        {"access_token": "%s", "token_type": "Bearer", "expires_in": 3600}
                        """.formatted(MOCK_TOKEN))));
    }

    @AfterClass(alwaysRun = true)
    public void stopWireMock() {
        if (wireMock != null) {
            wireMock.stop();
        }
    }
}