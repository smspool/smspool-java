/*
 * SMSPool API
 * Every endpoint accepts its parameters as form fields (POST) or query parameters (GET). A JSON object body (`Content-Type: application/json`) works too: its top-level fields are read as parameters; a parameter that is also in the query string or form body wins.  Authenticate with your API key from https://www.smspool.net/my/settings as a bearer token: `Authorization: Bearer <key>`. A `key` field in a POST body works too. Keep the key out of the URL: a URL is saved in browser history and can be recorded by proxies and logs on the way to us.  Use of the API is subject to the [Terms of Service](https://www.smspool.net/tos#api). Article 11 covers API use: sanctions and geographic restrictions, what you must require of your own users if you resell the service, and the safekeeping of keys.  ## Errors  An error answers with `success: 0`, a human-readable `message` and, where the API can name the cause, a machine-readable `type`. Check `type`, not the text of `message`. Parameter and key errors also carry `errors`, one entry per problem (`message`, `param`, `type`); the top-level `message` and `type` repeat the API key's entry when there is one, otherwise the first.  | `type` | HTTP | Meaning | | --- | --- | --- | | `MISSING_PARAMETER` | 400 | A required parameter was not sent | | `INVALID_PARAMETER` | varies | A parameter has a value the endpoint cannot use | | `INVALID_POOL` | 400 | `/purchase/sms`: the `pool` name does not exist | | `INVALID_KEY` | 401 / 403 | The API key is malformed (401) or unknown or revoked (403) | | `API_KEY_SCOPE` | 403 | The API key is not allowed to call this endpoint, or not from this IP address | | `RATE_LIMITED` | 429 | Too many requests; wait for the `Retry-After` header's seconds | | `IDEMPOTENCY_IN_PROGRESS` | 409 | The first request with this `Idempotency-Key` has not finished |  Endpoints add their own types (for example `OUT_OF_STOCK`). Older errors may have no `type`.  ## Idempotent purchases  `/purchase/sms`, `/purchase/rental`, `/esim/purchase` and `/voucher/generate` accept an optional `Idempotency-Key` header (or an `idempotency_key` parameter): 1 to 128 printable ASCII characters that you choose, unique per purchase, for example a UUID. If a request times out, send it again with the same key:  - the first request runs normally; - a repeat within 24 hours answers with the first request's status and body and the header `Idempotent-Replay: true`, and buys nothing; - a repeat while the first is still running answers `409` with `type: IDEMPOTENCY_IN_PROGRESS`; retry shortly.  A request that bought nothing (`success: 0`) does not use up its key, so it can be retried with the same one. A key belongs to your account and the endpoint. Requests without a key behave as they always have.  ## MCP server for AI assistants  `https://api.smspool.net/mcp` is a [Model Context Protocol](https://modelcontextprotocol.io) server: connect an AI assistant or agent to it (Claude, Cursor, VS Code and other MCP clients) and it can look up services and prices, order numbers, read the SMS codes and manage rentals for you.  Add it as a remote server (transport: Streamable HTTP) and send your API key as the header `Authorization: Bearer <key>`. In Claude Code, for example:  ``` claude mcp add --transport http smspool https://api.smspool.net/mcp --header \"Authorization: Bearer <key>\" ```  Or in a client that reads a JSON configuration:  ```json {\"mcpServers\": {\"smspool\": {\"type\": \"http\", \"url\": \"https://api.smspool.net/mcp\", \"headers\": {\"Authorization\": \"Bearer <key>\"}}}} ```  Give the assistant its own key rather than your main one: create one under [API keys](https://www.smspool.net/my/api_key) with the scope **Orders** (it can buy, cancel and refund) or **Read only** (it can look but not spend), and revoke it there when you are done. Without a key the catalog and price tools still work.  | Tools | What they do | Key | | --- | --- | --- | | `list_countries`, `search_services`, `list_pools`, `get_price`, `suggest_countries`, `check_stock`, `list_rentals`, `get_rental_pricing` | Catalog, prices and stock | none | | `get_balance`, `list_active_orders`, `get_order_history`, `check_order`, `list_my_rentals`, `get_rental_status`, `get_rental_messages` | Your balance, orders, SMS codes and rentals | Read only | | `order_sms`, `cancel_order`, `resend_sms`, `order_rental`, `extend_rental`, `refund_rental` | Buy, cancel and refund; these spend or return balance | Orders |  Each tool runs the API endpoint of the same purpose, so prices, rate limits, key scopes and IP allowlists are the same as for the API itself. The tools that change something are marked as such, so a client can ask you before it runs them. Deposits, account settings and API keys cannot be reached through the MCP server.  ## Webhooks  Instead of polling `/sms/check`, set a webhook URL under Settings → Developer and receive each SMS as a signed JSON `POST`. The events are listed under Webhooks below; setup, retries and signature checks are described in [How to set up webhooks](https://www.smspool.net/article/how-to-setup-webhooks-for-smspool-ec19b80ade92).  ## Health check  `GET /up` needs no key and answers `200 {\"status\":\"ok\",...}` or `503 {\"status\":\"degraded\",...}`.
 *
 * The version of the OpenAPI document: 1.0
 * 
 *
 * NOTE: This class is auto generated by OpenAPI Generator (https://openapi-generator.tech).
 * https://openapi-generator.tech
 * Do not edit the class manually.
 */


package io.github.smspool.api;

import io.github.smspool.ApiCallback;
import io.github.smspool.ApiClient;
import io.github.smspool.ApiException;
import io.github.smspool.ApiResponse;
import io.github.smspool.Configuration;
import io.github.smspool.Pair;
import io.github.smspool.ProgressRequestBody;
import io.github.smspool.ProgressResponseBody;

import com.google.gson.reflect.TypeToken;

import java.io.IOException;


import java.math.BigDecimal;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PricingApi {
    private ApiClient localVarApiClient;
    private int localHostIndex;
    private String localCustomBaseUrl;

    public PricingApi() {
        this(Configuration.getDefaultApiClient());
    }

    public PricingApi(ApiClient apiClient) {
        this.localVarApiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return localVarApiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.localVarApiClient = apiClient;
    }

    public int getHostIndex() {
        return localHostIndex;
    }

    public void setHostIndex(int hostIndex) {
        this.localHostIndex = hostIndex;
    }

    public String getCustomBaseUrl() {
        return localCustomBaseUrl;
    }

    public void setCustomBaseUrl(String customBaseUrl) {
        this.localCustomBaseUrl = customBaseUrl;
    }

    /**
     * Build call for requestPrice
     * @param country Country retrieved from &#39;&#39;Country list\\\&quot; endpoint (required)
     * @param service Service retrieved from &#39;&#39;Service list\\\&quot; endpoint (required)
     * @param pool Pool retrieved from &#39;&#39;Pool list\\\&quot; endpoint (optional)
     * @param skipSuccessRate  (optional)
     * @param _callback Callback for upload/download progress
     * @return Call to execute
     * @throws ApiException If fail to serialize the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 400 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call requestPriceCall(@javax.annotation.Nonnull String country, @javax.annotation.Nonnull String service, @javax.annotation.Nullable String pool, @javax.annotation.Nullable String skipSuccessRate, final ApiCallback _callback) throws ApiException {
        String basePath = null;
        // Operation Servers
        String[] localBasePaths = new String[] {  };

        // Determine Base Path to Use
        if (localCustomBaseUrl != null){
            basePath = localCustomBaseUrl;
        } else if ( localBasePaths.length > 0 ) {
            basePath = localBasePaths[localHostIndex];
        } else {
            basePath = null;
        }

        Object localVarPostBody = null;

        // create path and map variables
        String localVarPath = "/request/price";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        if (country != null) {
            localVarFormParams.put("country", country);
        }

        if (service != null) {
            localVarFormParams.put("service", service);
        }

        if (pool != null) {
            localVarFormParams.put("pool", pool);
        }

        if (skipSuccessRate != null) {
            localVarFormParams.put("skip_success_rate", skipSuccessRate);
        }

        final String[] localVarAccepts = {
            "application/json"
        };
        final String localVarAccept = localVarApiClient.selectHeaderAccept(localVarAccepts);
        if (localVarAccept != null) {
            localVarHeaderParams.put("Accept", localVarAccept);
        }

        final String[] localVarContentTypes = {
            "application/x-www-form-urlencoded"
        };
        final String localVarContentType = localVarApiClient.selectHeaderContentType(localVarContentTypes);
        if (localVarContentType != null) {
            localVarHeaderParams.put("Content-Type", localVarContentType);
        }

        String[] localVarAuthNames = new String[] {  };
        return localVarApiClient.buildCall(basePath, localVarPath, "POST", localVarQueryParams, localVarCollectionQueryParams, localVarPostBody, localVarHeaderParams, localVarCookieParams, localVarFormParams, localVarAuthNames, _callback);
    }

    @SuppressWarnings("rawtypes")
    private okhttp3.Call requestPriceValidateBeforeCall(@javax.annotation.Nonnull String country, @javax.annotation.Nonnull String service, @javax.annotation.Nullable String pool, @javax.annotation.Nullable String skipSuccessRate, final ApiCallback _callback) throws ApiException {
        // verify the required parameter 'country' is set
        if (country == null) {
            throw new ApiException("Missing the required parameter 'country' when calling requestPrice(Async)");
        }

        // verify the required parameter 'service' is set
        if (service == null) {
            throw new ApiException("Missing the required parameter 'service' when calling requestPrice(Async)");
        }

        return requestPriceCall(country, service, pool, skipSuccessRate, _callback);

    }

    /**
     * Retrieve specific price &amp; Success Rate
     * 
     * @param country Country retrieved from &#39;&#39;Country list\\\&quot; endpoint (required)
     * @param service Service retrieved from &#39;&#39;Service list\\\&quot; endpoint (required)
     * @param pool Pool retrieved from &#39;&#39;Pool list\\\&quot; endpoint (optional)
     * @param skipSuccessRate  (optional)
     * @return Object
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 400 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public Object requestPrice(@javax.annotation.Nonnull String country, @javax.annotation.Nonnull String service, @javax.annotation.Nullable String pool, @javax.annotation.Nullable String skipSuccessRate) throws ApiException {
        ApiResponse<Object> localVarResp = requestPriceWithHttpInfo(country, service, pool, skipSuccessRate);
        return localVarResp.getData();
    }

    /**
     * Retrieve specific price &amp; Success Rate
     * 
     * @param country Country retrieved from &#39;&#39;Country list\\\&quot; endpoint (required)
     * @param service Service retrieved from &#39;&#39;Service list\\\&quot; endpoint (required)
     * @param pool Pool retrieved from &#39;&#39;Pool list\\\&quot; endpoint (optional)
     * @param skipSuccessRate  (optional)
     * @return ApiResponse&lt;Object&gt;
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 400 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public ApiResponse<Object> requestPriceWithHttpInfo(@javax.annotation.Nonnull String country, @javax.annotation.Nonnull String service, @javax.annotation.Nullable String pool, @javax.annotation.Nullable String skipSuccessRate) throws ApiException {
        okhttp3.Call localVarCall = requestPriceValidateBeforeCall(country, service, pool, skipSuccessRate, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Retrieve specific price &amp; Success Rate (asynchronously)
     * 
     * @param country Country retrieved from &#39;&#39;Country list\\\&quot; endpoint (required)
     * @param service Service retrieved from &#39;&#39;Service list\\\&quot; endpoint (required)
     * @param pool Pool retrieved from &#39;&#39;Pool list\\\&quot; endpoint (optional)
     * @param skipSuccessRate  (optional)
     * @param _callback The callback to be executed when the API call finishes
     * @return The request call
     * @throws ApiException If fail to process the API call, e.g. serializing the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 400 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call requestPriceAsync(@javax.annotation.Nonnull String country, @javax.annotation.Nonnull String service, @javax.annotation.Nullable String pool, @javax.annotation.Nullable String skipSuccessRate, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = requestPriceValidateBeforeCall(country, service, pool, skipSuccessRate, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for requestPricing
     * @param country Optional parameter to request services per country (optional)
     * @param service Service name or service ID which can be retrieved at the /service/retrieve_all endpoint (optional)
     * @param pool  (optional)
     * @param maxPrice  (optional)
     * @param _callback Callback for upload/download progress
     * @return Call to execute
     * @throws ApiException If fail to serialize the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call requestPricingCall(@javax.annotation.Nullable String country, @javax.annotation.Nullable String service, @javax.annotation.Nullable String pool, @javax.annotation.Nullable BigDecimal maxPrice, final ApiCallback _callback) throws ApiException {
        String basePath = null;
        // Operation Servers
        String[] localBasePaths = new String[] {  };

        // Determine Base Path to Use
        if (localCustomBaseUrl != null){
            basePath = localCustomBaseUrl;
        } else if ( localBasePaths.length > 0 ) {
            basePath = localBasePaths[localHostIndex];
        } else {
            basePath = null;
        }

        Object localVarPostBody = null;

        // create path and map variables
        String localVarPath = "/request/pricing";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        if (country != null) {
            localVarFormParams.put("country", country);
        }

        if (service != null) {
            localVarFormParams.put("service", service);
        }

        if (pool != null) {
            localVarFormParams.put("pool", pool);
        }

        if (maxPrice != null) {
            localVarFormParams.put("max_price", maxPrice);
        }

        final String[] localVarAccepts = {
            "application/json"
        };
        final String localVarAccept = localVarApiClient.selectHeaderAccept(localVarAccepts);
        if (localVarAccept != null) {
            localVarHeaderParams.put("Accept", localVarAccept);
        }

        final String[] localVarContentTypes = {
            "application/x-www-form-urlencoded"
        };
        final String localVarContentType = localVarApiClient.selectHeaderContentType(localVarContentTypes);
        if (localVarContentType != null) {
            localVarHeaderParams.put("Content-Type", localVarContentType);
        }

        String[] localVarAuthNames = new String[] {  };
        return localVarApiClient.buildCall(basePath, localVarPath, "POST", localVarQueryParams, localVarCollectionQueryParams, localVarPostBody, localVarHeaderParams, localVarCookieParams, localVarFormParams, localVarAuthNames, _callback);
    }

    @SuppressWarnings("rawtypes")
    private okhttp3.Call requestPricingValidateBeforeCall(@javax.annotation.Nullable String country, @javax.annotation.Nullable String service, @javax.annotation.Nullable String pool, @javax.annotation.Nullable BigDecimal maxPrice, final ApiCallback _callback) throws ApiException {
        return requestPricingCall(country, service, pool, maxPrice, _callback);

    }

    /**
     * Retrieve all pricing
     * Retrieves prices, optionally filtered by country, service, pool and maximum price (&#x60;max_price&#x60; is rounded to two decimals).  Without any filter the response is the full catalog (about 20 MB), rebuilt once an hour. It is sent with &#x60;ETag&#x60;, &#x60;Last-Modified&#x60; and &#x60;Cache-Control&#x60; headers: send &#x60;If-None-Match&#x60; (or &#x60;If-Modified-Since&#x60;) with your next request and you get &#x60;304 Not Modified&#x60; with no body while the catalog has not changed.
     * @param country Optional parameter to request services per country (optional)
     * @param service Service name or service ID which can be retrieved at the /service/retrieve_all endpoint (optional)
     * @param pool  (optional)
     * @param maxPrice  (optional)
     * @return Object
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
     </table>
     */
    public Object requestPricing(@javax.annotation.Nullable String country, @javax.annotation.Nullable String service, @javax.annotation.Nullable String pool, @javax.annotation.Nullable BigDecimal maxPrice) throws ApiException {
        ApiResponse<Object> localVarResp = requestPricingWithHttpInfo(country, service, pool, maxPrice);
        return localVarResp.getData();
    }

    /**
     * Retrieve all pricing
     * Retrieves prices, optionally filtered by country, service, pool and maximum price (&#x60;max_price&#x60; is rounded to two decimals).  Without any filter the response is the full catalog (about 20 MB), rebuilt once an hour. It is sent with &#x60;ETag&#x60;, &#x60;Last-Modified&#x60; and &#x60;Cache-Control&#x60; headers: send &#x60;If-None-Match&#x60; (or &#x60;If-Modified-Since&#x60;) with your next request and you get &#x60;304 Not Modified&#x60; with no body while the catalog has not changed.
     * @param country Optional parameter to request services per country (optional)
     * @param service Service name or service ID which can be retrieved at the /service/retrieve_all endpoint (optional)
     * @param pool  (optional)
     * @param maxPrice  (optional)
     * @return ApiResponse&lt;Object&gt;
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
     </table>
     */
    public ApiResponse<Object> requestPricingWithHttpInfo(@javax.annotation.Nullable String country, @javax.annotation.Nullable String service, @javax.annotation.Nullable String pool, @javax.annotation.Nullable BigDecimal maxPrice) throws ApiException {
        okhttp3.Call localVarCall = requestPricingValidateBeforeCall(country, service, pool, maxPrice, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Retrieve all pricing (asynchronously)
     * Retrieves prices, optionally filtered by country, service, pool and maximum price (&#x60;max_price&#x60; is rounded to two decimals).  Without any filter the response is the full catalog (about 20 MB), rebuilt once an hour. It is sent with &#x60;ETag&#x60;, &#x60;Last-Modified&#x60; and &#x60;Cache-Control&#x60; headers: send &#x60;If-None-Match&#x60; (or &#x60;If-Modified-Since&#x60;) with your next request and you get &#x60;304 Not Modified&#x60; with no body while the catalog has not changed.
     * @param country Optional parameter to request services per country (optional)
     * @param service Service name or service ID which can be retrieved at the /service/retrieve_all endpoint (optional)
     * @param pool  (optional)
     * @param maxPrice  (optional)
     * @param _callback The callback to be executed when the API call finishes
     * @return The request call
     * @throws ApiException If fail to process the API call, e.g. serializing the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call requestPricingAsync(@javax.annotation.Nullable String country, @javax.annotation.Nullable String service, @javax.annotation.Nullable String pool, @javax.annotation.Nullable BigDecimal maxPrice, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = requestPricingValidateBeforeCall(country, service, pool, maxPrice, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
}
