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



import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RentalApi {
    private ApiClient localVarApiClient;
    private int localHostIndex;
    private String localCustomBaseUrl;

    public RentalApi() {
        this(Configuration.getDefaultApiClient());
    }

    public RentalApi(ApiClient apiClient) {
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
     * Build call for purchaseRental
     * @param id Rental ID retrieved from Retrieve Rental IDs (required)
     * @param days  (required)
     * @param idempotencyKey  (optional)
     * @param serviceId Optional value on which service you&#39;d purchase the rental for (optional)
     * @param createToken Create a rental token which allows you to share this specific rental (optional)
     * @param city  (optional)
     * @param state  (optional)
     * @param zipcode  (optional)
     * @param _callback Callback for upload/download progress
     * @return Call to execute
     * @throws ApiException If fail to serialize the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 400 </td><td> Error </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
        <tr><td> 409 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call purchaseRentalCall(@javax.annotation.Nonnull Integer id, @javax.annotation.Nonnull Integer days, @javax.annotation.Nullable String idempotencyKey, @javax.annotation.Nullable Integer serviceId, @javax.annotation.Nullable Integer createToken, @javax.annotation.Nullable String city, @javax.annotation.Nullable String state, @javax.annotation.Nullable String zipcode, final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/purchase/rental";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        if (id != null) {
            localVarFormParams.put("id", id);
        }

        if (days != null) {
            localVarFormParams.put("days", days);
        }

        if (serviceId != null) {
            localVarFormParams.put("service_id", serviceId);
        }

        if (createToken != null) {
            localVarFormParams.put("create_token", createToken);
        }

        if (city != null) {
            localVarFormParams.put("city", city);
        }

        if (state != null) {
            localVarFormParams.put("state", state);
        }

        if (zipcode != null) {
            localVarFormParams.put("zipcode", zipcode);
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

        if (idempotencyKey != null) {
            localVarHeaderParams.put("Idempotency-Key", localVarApiClient.parameterToString(idempotencyKey));
        }


        String[] localVarAuthNames = new String[] { "bearerAuth" };
        return localVarApiClient.buildCall(basePath, localVarPath, "POST", localVarQueryParams, localVarCollectionQueryParams, localVarPostBody, localVarHeaderParams, localVarCookieParams, localVarFormParams, localVarAuthNames, _callback);
    }

    @SuppressWarnings("rawtypes")
    private okhttp3.Call purchaseRentalValidateBeforeCall(@javax.annotation.Nonnull Integer id, @javax.annotation.Nonnull Integer days, @javax.annotation.Nullable String idempotencyKey, @javax.annotation.Nullable Integer serviceId, @javax.annotation.Nullable Integer createToken, @javax.annotation.Nullable String city, @javax.annotation.Nullable String state, @javax.annotation.Nullable String zipcode, final ApiCallback _callback) throws ApiException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new ApiException("Missing the required parameter 'id' when calling purchaseRental(Async)");
        }

        // verify the required parameter 'days' is set
        if (days == null) {
            throw new ApiException("Missing the required parameter 'days' when calling purchaseRental(Async)");
        }

        return purchaseRentalCall(id, days, idempotencyKey, serviceId, createToken, city, state, zipcode, _callback);

    }

    /**
     * Order Rental
     * 
     * @param id Rental ID retrieved from Retrieve Rental IDs (required)
     * @param days  (required)
     * @param idempotencyKey  (optional)
     * @param serviceId Optional value on which service you&#39;d purchase the rental for (optional)
     * @param createToken Create a rental token which allows you to share this specific rental (optional)
     * @param city  (optional)
     * @param state  (optional)
     * @param zipcode  (optional)
     * @return Object
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 400 </td><td> Error </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
        <tr><td> 409 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public Object purchaseRental(@javax.annotation.Nonnull Integer id, @javax.annotation.Nonnull Integer days, @javax.annotation.Nullable String idempotencyKey, @javax.annotation.Nullable Integer serviceId, @javax.annotation.Nullable Integer createToken, @javax.annotation.Nullable String city, @javax.annotation.Nullable String state, @javax.annotation.Nullable String zipcode) throws ApiException {
        ApiResponse<Object> localVarResp = purchaseRentalWithHttpInfo(id, days, idempotencyKey, serviceId, createToken, city, state, zipcode);
        return localVarResp.getData();
    }

    /**
     * Order Rental
     * 
     * @param id Rental ID retrieved from Retrieve Rental IDs (required)
     * @param days  (required)
     * @param idempotencyKey  (optional)
     * @param serviceId Optional value on which service you&#39;d purchase the rental for (optional)
     * @param createToken Create a rental token which allows you to share this specific rental (optional)
     * @param city  (optional)
     * @param state  (optional)
     * @param zipcode  (optional)
     * @return ApiResponse&lt;Object&gt;
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 400 </td><td> Error </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
        <tr><td> 409 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public ApiResponse<Object> purchaseRentalWithHttpInfo(@javax.annotation.Nonnull Integer id, @javax.annotation.Nonnull Integer days, @javax.annotation.Nullable String idempotencyKey, @javax.annotation.Nullable Integer serviceId, @javax.annotation.Nullable Integer createToken, @javax.annotation.Nullable String city, @javax.annotation.Nullable String state, @javax.annotation.Nullable String zipcode) throws ApiException {
        okhttp3.Call localVarCall = purchaseRentalValidateBeforeCall(id, days, idempotencyKey, serviceId, createToken, city, state, zipcode, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Order Rental (asynchronously)
     * 
     * @param id Rental ID retrieved from Retrieve Rental IDs (required)
     * @param days  (required)
     * @param idempotencyKey  (optional)
     * @param serviceId Optional value on which service you&#39;d purchase the rental for (optional)
     * @param createToken Create a rental token which allows you to share this specific rental (optional)
     * @param city  (optional)
     * @param state  (optional)
     * @param zipcode  (optional)
     * @param _callback The callback to be executed when the API call finishes
     * @return The request call
     * @throws ApiException If fail to process the API call, e.g. serializing the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 400 </td><td> Error </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
        <tr><td> 409 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call purchaseRentalAsync(@javax.annotation.Nonnull Integer id, @javax.annotation.Nonnull Integer days, @javax.annotation.Nullable String idempotencyKey, @javax.annotation.Nullable Integer serviceId, @javax.annotation.Nullable Integer createToken, @javax.annotation.Nullable String city, @javax.annotation.Nullable String state, @javax.annotation.Nullable String zipcode, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = purchaseRentalValidateBeforeCall(id, days, idempotencyKey, serviceId, createToken, city, state, zipcode, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for rentalAutoExtend
     * @param rentalCode The retrieved rental code from the &#x60;Order rental&#x60; endpoint. (required)
     * @param _callback Callback for upload/download progress
     * @return Call to execute
     * @throws ApiException If fail to serialize the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call rentalAutoExtendCall(@javax.annotation.Nonnull String rentalCode, final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/rental/auto_extend";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        if (rentalCode != null) {
            localVarFormParams.put("rental_code", rentalCode);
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

        String[] localVarAuthNames = new String[] { "bearerAuth" };
        return localVarApiClient.buildCall(basePath, localVarPath, "POST", localVarQueryParams, localVarCollectionQueryParams, localVarPostBody, localVarHeaderParams, localVarCookieParams, localVarFormParams, localVarAuthNames, _callback);
    }

    @SuppressWarnings("rawtypes")
    private okhttp3.Call rentalAutoExtendValidateBeforeCall(@javax.annotation.Nonnull String rentalCode, final ApiCallback _callback) throws ApiException {
        // verify the required parameter 'rentalCode' is set
        if (rentalCode == null) {
            throw new ApiException("Missing the required parameter 'rentalCode' when calling rentalAutoExtend(Async)");
        }

        return rentalAutoExtendCall(rentalCode, _callback);

    }

    /**
     * Enable Auto Extend Rental
     * 
     * @param rentalCode The retrieved rental code from the &#x60;Order rental&#x60; endpoint. (required)
     * @return Object
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
     </table>
     */
    public Object rentalAutoExtend(@javax.annotation.Nonnull String rentalCode) throws ApiException {
        ApiResponse<Object> localVarResp = rentalAutoExtendWithHttpInfo(rentalCode);
        return localVarResp.getData();
    }

    /**
     * Enable Auto Extend Rental
     * 
     * @param rentalCode The retrieved rental code from the &#x60;Order rental&#x60; endpoint. (required)
     * @return ApiResponse&lt;Object&gt;
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
     </table>
     */
    public ApiResponse<Object> rentalAutoExtendWithHttpInfo(@javax.annotation.Nonnull String rentalCode) throws ApiException {
        okhttp3.Call localVarCall = rentalAutoExtendValidateBeforeCall(rentalCode, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Enable Auto Extend Rental (asynchronously)
     * 
     * @param rentalCode The retrieved rental code from the &#x60;Order rental&#x60; endpoint. (required)
     * @param _callback The callback to be executed when the API call finishes
     * @return The request call
     * @throws ApiException If fail to process the API call, e.g. serializing the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call rentalAutoExtendAsync(@javax.annotation.Nonnull String rentalCode, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = rentalAutoExtendValidateBeforeCall(rentalCode, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for rentalExtend
     * @param days  (required)
     * @param rentalCode The retrieved rental code from the &#x60;Order rental&#x60; endpoint. (required)
     * @param _callback Callback for upload/download progress
     * @return Call to execute
     * @throws ApiException If fail to serialize the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
        <tr><td> 404 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call rentalExtendCall(@javax.annotation.Nonnull Integer days, @javax.annotation.Nonnull String rentalCode, final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/rental/extend";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        if (days != null) {
            localVarFormParams.put("days", days);
        }

        if (rentalCode != null) {
            localVarFormParams.put("rental_code", rentalCode);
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

        String[] localVarAuthNames = new String[] { "bearerAuth" };
        return localVarApiClient.buildCall(basePath, localVarPath, "POST", localVarQueryParams, localVarCollectionQueryParams, localVarPostBody, localVarHeaderParams, localVarCookieParams, localVarFormParams, localVarAuthNames, _callback);
    }

    @SuppressWarnings("rawtypes")
    private okhttp3.Call rentalExtendValidateBeforeCall(@javax.annotation.Nonnull Integer days, @javax.annotation.Nonnull String rentalCode, final ApiCallback _callback) throws ApiException {
        // verify the required parameter 'days' is set
        if (days == null) {
            throw new ApiException("Missing the required parameter 'days' when calling rentalExtend(Async)");
        }

        // verify the required parameter 'rentalCode' is set
        if (rentalCode == null) {
            throw new ApiException("Missing the required parameter 'rentalCode' when calling rentalExtend(Async)");
        }

        return rentalExtendCall(days, rentalCode, _callback);

    }

    /**
     * Extend Rental
     * 
     * @param days  (required)
     * @param rentalCode The retrieved rental code from the &#x60;Order rental&#x60; endpoint. (required)
     * @return Object
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
        <tr><td> 404 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public Object rentalExtend(@javax.annotation.Nonnull Integer days, @javax.annotation.Nonnull String rentalCode) throws ApiException {
        ApiResponse<Object> localVarResp = rentalExtendWithHttpInfo(days, rentalCode);
        return localVarResp.getData();
    }

    /**
     * Extend Rental
     * 
     * @param days  (required)
     * @param rentalCode The retrieved rental code from the &#x60;Order rental&#x60; endpoint. (required)
     * @return ApiResponse&lt;Object&gt;
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
        <tr><td> 404 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public ApiResponse<Object> rentalExtendWithHttpInfo(@javax.annotation.Nonnull Integer days, @javax.annotation.Nonnull String rentalCode) throws ApiException {
        okhttp3.Call localVarCall = rentalExtendValidateBeforeCall(days, rentalCode, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Extend Rental (asynchronously)
     * 
     * @param days  (required)
     * @param rentalCode The retrieved rental code from the &#x60;Order rental&#x60; endpoint. (required)
     * @param _callback The callback to be executed when the API call finishes
     * @return The request call
     * @throws ApiException If fail to process the API call, e.g. serializing the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
        <tr><td> 404 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call rentalExtendAsync(@javax.annotation.Nonnull Integer days, @javax.annotation.Nonnull String rentalCode, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = rentalExtendValidateBeforeCall(days, rentalCode, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for rentalHistory
     * @param _callback Callback for upload/download progress
     * @return Call to execute
     * @throws ApiException If fail to serialize the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call rentalHistoryCall(final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/rental/history";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        final String[] localVarAccepts = {
            "application/json"
        };
        final String localVarAccept = localVarApiClient.selectHeaderAccept(localVarAccepts);
        if (localVarAccept != null) {
            localVarHeaderParams.put("Accept", localVarAccept);
        }

        final String[] localVarContentTypes = {
        };
        final String localVarContentType = localVarApiClient.selectHeaderContentType(localVarContentTypes);
        if (localVarContentType != null) {
            localVarHeaderParams.put("Content-Type", localVarContentType);
        }

        String[] localVarAuthNames = new String[] { "bearerAuth" };
        return localVarApiClient.buildCall(basePath, localVarPath, "POST", localVarQueryParams, localVarCollectionQueryParams, localVarPostBody, localVarHeaderParams, localVarCookieParams, localVarFormParams, localVarAuthNames, _callback);
    }

    @SuppressWarnings("rawtypes")
    private okhttp3.Call rentalHistoryValidateBeforeCall(final ApiCallback _callback) throws ApiException {
        return rentalHistoryCall(_callback);

    }

    /**
     * Rental History
     * Retrieve a history of all your rental actions.
     * @return Object
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
     </table>
     */
    public Object rentalHistory() throws ApiException {
        ApiResponse<Object> localVarResp = rentalHistoryWithHttpInfo();
        return localVarResp.getData();
    }

    /**
     * Rental History
     * Retrieve a history of all your rental actions.
     * @return ApiResponse&lt;Object&gt;
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
     </table>
     */
    public ApiResponse<Object> rentalHistoryWithHttpInfo() throws ApiException {
        okhttp3.Call localVarCall = rentalHistoryValidateBeforeCall(null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Rental History (asynchronously)
     * Retrieve a history of all your rental actions.
     * @param _callback The callback to be executed when the API call finishes
     * @return The request call
     * @throws ApiException If fail to process the API call, e.g. serializing the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call rentalHistoryAsync(final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = rentalHistoryValidateBeforeCall(_callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for rentalInfo
     * @param rentalCode The retrieved rental code from the &#x60;Order rental&#x60; endpoint. (required)
     * @param _callback Callback for upload/download progress
     * @return Call to execute
     * @throws ApiException If fail to serialize the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
        <tr><td> 404 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call rentalInfoCall(@javax.annotation.Nonnull String rentalCode, final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/rental/info";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        if (rentalCode != null) {
            localVarFormParams.put("rental_code", rentalCode);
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

        String[] localVarAuthNames = new String[] { "bearerAuth" };
        return localVarApiClient.buildCall(basePath, localVarPath, "POST", localVarQueryParams, localVarCollectionQueryParams, localVarPostBody, localVarHeaderParams, localVarCookieParams, localVarFormParams, localVarAuthNames, _callback);
    }

    @SuppressWarnings("rawtypes")
    private okhttp3.Call rentalInfoValidateBeforeCall(@javax.annotation.Nonnull String rentalCode, final ApiCallback _callback) throws ApiException {
        // verify the required parameter 'rentalCode' is set
        if (rentalCode == null) {
            throw new ApiException("Missing the required parameter 'rentalCode' when calling rentalInfo(Async)");
        }

        return rentalInfoCall(rentalCode, _callback);

    }

    /**
     * Retrieve Rental Info
     * Retrieve rental information
     * @param rentalCode The retrieved rental code from the &#x60;Order rental&#x60; endpoint. (required)
     * @return Object
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
        <tr><td> 404 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public Object rentalInfo(@javax.annotation.Nonnull String rentalCode) throws ApiException {
        ApiResponse<Object> localVarResp = rentalInfoWithHttpInfo(rentalCode);
        return localVarResp.getData();
    }

    /**
     * Retrieve Rental Info
     * Retrieve rental information
     * @param rentalCode The retrieved rental code from the &#x60;Order rental&#x60; endpoint. (required)
     * @return ApiResponse&lt;Object&gt;
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
        <tr><td> 404 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public ApiResponse<Object> rentalInfoWithHttpInfo(@javax.annotation.Nonnull String rentalCode) throws ApiException {
        okhttp3.Call localVarCall = rentalInfoValidateBeforeCall(rentalCode, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Retrieve Rental Info (asynchronously)
     * Retrieve rental information
     * @param rentalCode The retrieved rental code from the &#x60;Order rental&#x60; endpoint. (required)
     * @param _callback The callback to be executed when the API call finishes
     * @return The request call
     * @throws ApiException If fail to process the API call, e.g. serializing the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
        <tr><td> 404 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call rentalInfoAsync(@javax.annotation.Nonnull String rentalCode, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = rentalInfoValidateBeforeCall(rentalCode, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for rentalRefund
     * @param rentalCode The retrieved rental code from the &#x60;Order rental&#x60; endpoint. (required)
     * @param _callback Callback for upload/download progress
     * @return Call to execute
     * @throws ApiException If fail to serialize the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
        <tr><td> 404 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call rentalRefundCall(@javax.annotation.Nonnull String rentalCode, final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/rental/refund";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        if (rentalCode != null) {
            localVarFormParams.put("rental_code", rentalCode);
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

        String[] localVarAuthNames = new String[] { "bearerAuth" };
        return localVarApiClient.buildCall(basePath, localVarPath, "POST", localVarQueryParams, localVarCollectionQueryParams, localVarPostBody, localVarHeaderParams, localVarCookieParams, localVarFormParams, localVarAuthNames, _callback);
    }

    @SuppressWarnings("rawtypes")
    private okhttp3.Call rentalRefundValidateBeforeCall(@javax.annotation.Nonnull String rentalCode, final ApiCallback _callback) throws ApiException {
        // verify the required parameter 'rentalCode' is set
        if (rentalCode == null) {
            throw new ApiException("Missing the required parameter 'rentalCode' when calling rentalRefund(Async)");
        }

        return rentalRefundCall(rentalCode, _callback);

    }

    /**
     * Refund Rental
     * 
     * @param rentalCode The retrieved rental code from the &#x60;Order rental&#x60; endpoint. (required)
     * @return Object
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
        <tr><td> 404 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public Object rentalRefund(@javax.annotation.Nonnull String rentalCode) throws ApiException {
        ApiResponse<Object> localVarResp = rentalRefundWithHttpInfo(rentalCode);
        return localVarResp.getData();
    }

    /**
     * Refund Rental
     * 
     * @param rentalCode The retrieved rental code from the &#x60;Order rental&#x60; endpoint. (required)
     * @return ApiResponse&lt;Object&gt;
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
        <tr><td> 404 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public ApiResponse<Object> rentalRefundWithHttpInfo(@javax.annotation.Nonnull String rentalCode) throws ApiException {
        okhttp3.Call localVarCall = rentalRefundValidateBeforeCall(rentalCode, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Refund Rental (asynchronously)
     * 
     * @param rentalCode The retrieved rental code from the &#x60;Order rental&#x60; endpoint. (required)
     * @param _callback The callback to be executed when the API call finishes
     * @return The request call
     * @throws ApiException If fail to process the API call, e.g. serializing the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
        <tr><td> 404 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call rentalRefundAsync(@javax.annotation.Nonnull String rentalCode, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = rentalRefundValidateBeforeCall(rentalCode, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for rentalReset
     * @param rentalCode The retrieved rental code from the &#x60;Order rental&#x60; endpoint. (required)
     * @param _callback Callback for upload/download progress
     * @return Call to execute
     * @throws ApiException If fail to serialize the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 400 </td><td> Error </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
        <tr><td> 404 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call rentalResetCall(@javax.annotation.Nonnull String rentalCode, final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/rental/reset";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        if (rentalCode != null) {
            localVarFormParams.put("rental_code", rentalCode);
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

        String[] localVarAuthNames = new String[] { "bearerAuth" };
        return localVarApiClient.buildCall(basePath, localVarPath, "POST", localVarQueryParams, localVarCollectionQueryParams, localVarPostBody, localVarHeaderParams, localVarCookieParams, localVarFormParams, localVarAuthNames, _callback);
    }

    @SuppressWarnings("rawtypes")
    private okhttp3.Call rentalResetValidateBeforeCall(@javax.annotation.Nonnull String rentalCode, final ApiCallback _callback) throws ApiException {
        // verify the required parameter 'rentalCode' is set
        if (rentalCode == null) {
            throw new ApiException("Missing the required parameter 'rentalCode' when calling rentalReset(Async)");
        }

        return rentalResetCall(rentalCode, _callback);

    }

    /**
     * Reset Rental
     * 
     * @param rentalCode The retrieved rental code from the &#x60;Order rental&#x60; endpoint. (required)
     * @return Object
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 400 </td><td> Error </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
        <tr><td> 404 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public Object rentalReset(@javax.annotation.Nonnull String rentalCode) throws ApiException {
        ApiResponse<Object> localVarResp = rentalResetWithHttpInfo(rentalCode);
        return localVarResp.getData();
    }

    /**
     * Reset Rental
     * 
     * @param rentalCode The retrieved rental code from the &#x60;Order rental&#x60; endpoint. (required)
     * @return ApiResponse&lt;Object&gt;
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 400 </td><td> Error </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
        <tr><td> 404 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public ApiResponse<Object> rentalResetWithHttpInfo(@javax.annotation.Nonnull String rentalCode) throws ApiException {
        okhttp3.Call localVarCall = rentalResetValidateBeforeCall(rentalCode, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Reset Rental (asynchronously)
     * 
     * @param rentalCode The retrieved rental code from the &#x60;Order rental&#x60; endpoint. (required)
     * @param _callback The callback to be executed when the API call finishes
     * @return The request call
     * @throws ApiException If fail to process the API call, e.g. serializing the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 400 </td><td> Error </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
        <tr><td> 404 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call rentalResetAsync(@javax.annotation.Nonnull String rentalCode, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = rentalResetValidateBeforeCall(rentalCode, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for rentalRetrieve
     * @param _callback Callback for upload/download progress
     * @return Call to execute
     * @throws ApiException If fail to serialize the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call rentalRetrieveCall(final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/rental/retrieve";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        final String[] localVarAccepts = {
            "application/json"
        };
        final String localVarAccept = localVarApiClient.selectHeaderAccept(localVarAccepts);
        if (localVarAccept != null) {
            localVarHeaderParams.put("Accept", localVarAccept);
        }

        final String[] localVarContentTypes = {
        };
        final String localVarContentType = localVarApiClient.selectHeaderContentType(localVarContentTypes);
        if (localVarContentType != null) {
            localVarHeaderParams.put("Content-Type", localVarContentType);
        }

        String[] localVarAuthNames = new String[] { "bearerAuth" };
        return localVarApiClient.buildCall(basePath, localVarPath, "POST", localVarQueryParams, localVarCollectionQueryParams, localVarPostBody, localVarHeaderParams, localVarCookieParams, localVarFormParams, localVarAuthNames, _callback);
    }

    @SuppressWarnings("rawtypes")
    private okhttp3.Call rentalRetrieveValidateBeforeCall(final ApiCallback _callback) throws ApiException {
        return rentalRetrieveCall(_callback);

    }

    /**
     * Retrieve Active Rentals
     * Retrieve a history of all your rental actions.
     * @return Object
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
     </table>
     */
    public Object rentalRetrieve() throws ApiException {
        ApiResponse<Object> localVarResp = rentalRetrieveWithHttpInfo();
        return localVarResp.getData();
    }

    /**
     * Retrieve Active Rentals
     * Retrieve a history of all your rental actions.
     * @return ApiResponse&lt;Object&gt;
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
     </table>
     */
    public ApiResponse<Object> rentalRetrieveWithHttpInfo() throws ApiException {
        okhttp3.Call localVarCall = rentalRetrieveValidateBeforeCall(null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Retrieve Active Rentals (asynchronously)
     * Retrieve a history of all your rental actions.
     * @param _callback The callback to be executed when the API call finishes
     * @return The request call
     * @throws ApiException If fail to process the API call, e.g. serializing the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call rentalRetrieveAsync(final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = rentalRetrieveValidateBeforeCall(_callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for rentalRetrieveAll
     * @param type Choose whether the rental is extendable or not with a 0 or 1 (required)
     * @param _callback Callback for upload/download progress
     * @return Call to execute
     * @throws ApiException If fail to serialize the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 404 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call rentalRetrieveAllCall(@javax.annotation.Nonnull Integer type, final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/rental/retrieve_all";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        if (type != null) {
            localVarFormParams.put("type", type);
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
    private okhttp3.Call rentalRetrieveAllValidateBeforeCall(@javax.annotation.Nonnull Integer type, final ApiCallback _callback) throws ApiException {
        // verify the required parameter 'type' is set
        if (type == null) {
            throw new ApiException("Missing the required parameter 'type' when calling rentalRetrieveAll(Async)");
        }

        return rentalRetrieveAllCall(type, _callback);

    }

    /**
     * Retrieve Rental IDs
     * Retrieve available rental products. Each listing includes &#x60;is_refundable&#x60; (&#x60;0&#x60; or &#x60;1&#x60;), &#x60;refund_within&#x60; (hours after purchase a refund is allowed; &#x60;0&#x60; when not refundable), and &#x60;refund_min_days&#x60; (minimum duration that is eligible for a refund; &#x60;0&#x60; when there is no duration floor or the rental is never refundable). Refunds also require that no messages have been received.
     * @param type Choose whether the rental is extendable or not with a 0 or 1 (required)
     * @return Object
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 404 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public Object rentalRetrieveAll(@javax.annotation.Nonnull Integer type) throws ApiException {
        ApiResponse<Object> localVarResp = rentalRetrieveAllWithHttpInfo(type);
        return localVarResp.getData();
    }

    /**
     * Retrieve Rental IDs
     * Retrieve available rental products. Each listing includes &#x60;is_refundable&#x60; (&#x60;0&#x60; or &#x60;1&#x60;), &#x60;refund_within&#x60; (hours after purchase a refund is allowed; &#x60;0&#x60; when not refundable), and &#x60;refund_min_days&#x60; (minimum duration that is eligible for a refund; &#x60;0&#x60; when there is no duration floor or the rental is never refundable). Refunds also require that no messages have been received.
     * @param type Choose whether the rental is extendable or not with a 0 or 1 (required)
     * @return ApiResponse&lt;Object&gt;
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 404 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public ApiResponse<Object> rentalRetrieveAllWithHttpInfo(@javax.annotation.Nonnull Integer type) throws ApiException {
        okhttp3.Call localVarCall = rentalRetrieveAllValidateBeforeCall(type, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Retrieve Rental IDs (asynchronously)
     * Retrieve available rental products. Each listing includes &#x60;is_refundable&#x60; (&#x60;0&#x60; or &#x60;1&#x60;), &#x60;refund_within&#x60; (hours after purchase a refund is allowed; &#x60;0&#x60; when not refundable), and &#x60;refund_min_days&#x60; (minimum duration that is eligible for a refund; &#x60;0&#x60; when there is no duration floor or the rental is never refundable). Refunds also require that no messages have been received.
     * @param type Choose whether the rental is extendable or not with a 0 or 1 (required)
     * @param _callback The callback to be executed when the API call finishes
     * @return The request call
     * @throws ApiException If fail to process the API call, e.g. serializing the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 404 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call rentalRetrieveAllAsync(@javax.annotation.Nonnull Integer type, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = rentalRetrieveAllValidateBeforeCall(type, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for rentalRetrieveHistory
     * @param _callback Callback for upload/download progress
     * @return Call to execute
     * @throws ApiException If fail to serialize the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call rentalRetrieveHistoryCall(final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/rental/retrieve_history";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        final String[] localVarAccepts = {
            "application/json"
        };
        final String localVarAccept = localVarApiClient.selectHeaderAccept(localVarAccepts);
        if (localVarAccept != null) {
            localVarHeaderParams.put("Accept", localVarAccept);
        }

        final String[] localVarContentTypes = {
        };
        final String localVarContentType = localVarApiClient.selectHeaderContentType(localVarContentTypes);
        if (localVarContentType != null) {
            localVarHeaderParams.put("Content-Type", localVarContentType);
        }

        String[] localVarAuthNames = new String[] { "bearerAuth" };
        return localVarApiClient.buildCall(basePath, localVarPath, "POST", localVarQueryParams, localVarCollectionQueryParams, localVarPostBody, localVarHeaderParams, localVarCookieParams, localVarFormParams, localVarAuthNames, _callback);
    }

    @SuppressWarnings("rawtypes")
    private okhttp3.Call rentalRetrieveHistoryValidateBeforeCall(final ApiCallback _callback) throws ApiException {
        return rentalRetrieveHistoryCall(_callback);

    }

    /**
     * Retrieve your rentals
     * List every rental on your account that was not refunded, including expired ones. For the actions taken on your rentals (activations, extensions, refunds) use **Rental History** instead.  - &#x60;rental&#x60;: the rental ID from **Retrieve Rental IDs** - &#x60;rental_code&#x60;: use it with the other rental endpoints, such as **Retrieve Rental Messages** - &#x60;expiration_date&#x60;: Unix timestamp - &#x60;source&#x60;: the pool the number comes from - &#x60;state&#x60;: the US state of the number, or &#x60;Unknown&#x60;
     * @return Object
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
     </table>
     */
    public Object rentalRetrieveHistory() throws ApiException {
        ApiResponse<Object> localVarResp = rentalRetrieveHistoryWithHttpInfo();
        return localVarResp.getData();
    }

    /**
     * Retrieve your rentals
     * List every rental on your account that was not refunded, including expired ones. For the actions taken on your rentals (activations, extensions, refunds) use **Rental History** instead.  - &#x60;rental&#x60;: the rental ID from **Retrieve Rental IDs** - &#x60;rental_code&#x60;: use it with the other rental endpoints, such as **Retrieve Rental Messages** - &#x60;expiration_date&#x60;: Unix timestamp - &#x60;source&#x60;: the pool the number comes from - &#x60;state&#x60;: the US state of the number, or &#x60;Unknown&#x60;
     * @return ApiResponse&lt;Object&gt;
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
     </table>
     */
    public ApiResponse<Object> rentalRetrieveHistoryWithHttpInfo() throws ApiException {
        okhttp3.Call localVarCall = rentalRetrieveHistoryValidateBeforeCall(null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Retrieve your rentals (asynchronously)
     * List every rental on your account that was not refunded, including expired ones. For the actions taken on your rentals (activations, extensions, refunds) use **Rental History** instead.  - &#x60;rental&#x60;: the rental ID from **Retrieve Rental IDs** - &#x60;rental_code&#x60;: use it with the other rental endpoints, such as **Retrieve Rental Messages** - &#x60;expiration_date&#x60;: Unix timestamp - &#x60;source&#x60;: the pool the number comes from - &#x60;state&#x60;: the US state of the number, or &#x60;Unknown&#x60;
     * @param _callback The callback to be executed when the API call finishes
     * @return The request call
     * @throws ApiException If fail to process the API call, e.g. serializing the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call rentalRetrieveHistoryAsync(final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = rentalRetrieveHistoryValidateBeforeCall(_callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for rentalRetrieveMessages
     * @param rentalCode The retrieved rental code from the &#x60;Order rental&#x60; endpoint. (required)
     * @param _callback Callback for upload/download progress
     * @return Call to execute
     * @throws ApiException If fail to serialize the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
        <tr><td> 404 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call rentalRetrieveMessagesCall(@javax.annotation.Nonnull String rentalCode, final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/rental/retrieve_messages";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        if (rentalCode != null) {
            localVarFormParams.put("rental_code", rentalCode);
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

        String[] localVarAuthNames = new String[] { "bearerAuth" };
        return localVarApiClient.buildCall(basePath, localVarPath, "POST", localVarQueryParams, localVarCollectionQueryParams, localVarPostBody, localVarHeaderParams, localVarCookieParams, localVarFormParams, localVarAuthNames, _callback);
    }

    @SuppressWarnings("rawtypes")
    private okhttp3.Call rentalRetrieveMessagesValidateBeforeCall(@javax.annotation.Nonnull String rentalCode, final ApiCallback _callback) throws ApiException {
        // verify the required parameter 'rentalCode' is set
        if (rentalCode == null) {
            throw new ApiException("Missing the required parameter 'rentalCode' when calling rentalRetrieveMessages(Async)");
        }

        return rentalRetrieveMessagesCall(rentalCode, _callback);

    }

    /**
     * Retrieve Rental Messages
     * Successful answers are cached for 3 seconds per rental, so polling faster than that returns the same data.
     * @param rentalCode The retrieved rental code from the &#x60;Order rental&#x60; endpoint. (required)
     * @return Object
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
        <tr><td> 404 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public Object rentalRetrieveMessages(@javax.annotation.Nonnull String rentalCode) throws ApiException {
        ApiResponse<Object> localVarResp = rentalRetrieveMessagesWithHttpInfo(rentalCode);
        return localVarResp.getData();
    }

    /**
     * Retrieve Rental Messages
     * Successful answers are cached for 3 seconds per rental, so polling faster than that returns the same data.
     * @param rentalCode The retrieved rental code from the &#x60;Order rental&#x60; endpoint. (required)
     * @return ApiResponse&lt;Object&gt;
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
        <tr><td> 404 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public ApiResponse<Object> rentalRetrieveMessagesWithHttpInfo(@javax.annotation.Nonnull String rentalCode) throws ApiException {
        okhttp3.Call localVarCall = rentalRetrieveMessagesValidateBeforeCall(rentalCode, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Retrieve Rental Messages (asynchronously)
     * Successful answers are cached for 3 seconds per rental, so polling faster than that returns the same data.
     * @param rentalCode The retrieved rental code from the &#x60;Order rental&#x60; endpoint. (required)
     * @param _callback The callback to be executed when the API call finishes
     * @return The request call
     * @throws ApiException If fail to process the API call, e.g. serializing the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
        <tr><td> 404 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call rentalRetrieveMessagesAsync(@javax.annotation.Nonnull String rentalCode, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = rentalRetrieveMessagesValidateBeforeCall(rentalCode, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for rentalRetrievePricing
     * @param id The rental ID retrieved from &#x60;Retrieve Rental IDs&#x60; (required)
     * @param service Service name or service ID which can be retrieved at the /service/retrieve_all endpoint (optional)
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
    public okhttp3.Call rentalRetrievePricingCall(@javax.annotation.Nonnull Integer id, @javax.annotation.Nullable String service, final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/rental/retrieve_pricing";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        if (id != null) {
            localVarFormParams.put("id", id);
        }

        if (service != null) {
            localVarFormParams.put("service", service);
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
    private okhttp3.Call rentalRetrievePricingValidateBeforeCall(@javax.annotation.Nonnull Integer id, @javax.annotation.Nullable String service, final ApiCallback _callback) throws ApiException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new ApiException("Missing the required parameter 'id' when calling rentalRetrievePricing(Async)");
        }

        return rentalRetrievePricingCall(id, service, _callback);

    }

    /**
     * Retrieve Rental Pricing
     * 
     * @param id The rental ID retrieved from &#x60;Retrieve Rental IDs&#x60; (required)
     * @param service Service name or service ID which can be retrieved at the /service/retrieve_all endpoint (optional)
     * @return Object
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
     </table>
     */
    public Object rentalRetrievePricing(@javax.annotation.Nonnull Integer id, @javax.annotation.Nullable String service) throws ApiException {
        ApiResponse<Object> localVarResp = rentalRetrievePricingWithHttpInfo(id, service);
        return localVarResp.getData();
    }

    /**
     * Retrieve Rental Pricing
     * 
     * @param id The rental ID retrieved from &#x60;Retrieve Rental IDs&#x60; (required)
     * @param service Service name or service ID which can be retrieved at the /service/retrieve_all endpoint (optional)
     * @return ApiResponse&lt;Object&gt;
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
     </table>
     */
    public ApiResponse<Object> rentalRetrievePricingWithHttpInfo(@javax.annotation.Nonnull Integer id, @javax.annotation.Nullable String service) throws ApiException {
        okhttp3.Call localVarCall = rentalRetrievePricingValidateBeforeCall(id, service, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Retrieve Rental Pricing (asynchronously)
     * 
     * @param id The rental ID retrieved from &#x60;Retrieve Rental IDs&#x60; (required)
     * @param service Service name or service ID which can be retrieved at the /service/retrieve_all endpoint (optional)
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
    public okhttp3.Call rentalRetrievePricingAsync(@javax.annotation.Nonnull Integer id, @javax.annotation.Nullable String service, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = rentalRetrievePricingValidateBeforeCall(id, service, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for rentalRetrieveServices
     * @param rental The rental ID retrieved from &#x60;Retrieve Rental IDs&#x60; (optional)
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
    public okhttp3.Call rentalRetrieveServicesCall(@javax.annotation.Nullable Integer rental, final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/rental/retrieve_services";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        if (rental != null) {
            localVarFormParams.put("rental", rental);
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
    private okhttp3.Call rentalRetrieveServicesValidateBeforeCall(@javax.annotation.Nullable Integer rental, final ApiCallback _callback) throws ApiException {
        return rentalRetrieveServicesCall(rental, _callback);

    }

    /**
     * Retrieve Rental Services
     * 
     * @param rental The rental ID retrieved from &#x60;Retrieve Rental IDs&#x60; (optional)
     * @return Object
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
     </table>
     */
    public Object rentalRetrieveServices(@javax.annotation.Nullable Integer rental) throws ApiException {
        ApiResponse<Object> localVarResp = rentalRetrieveServicesWithHttpInfo(rental);
        return localVarResp.getData();
    }

    /**
     * Retrieve Rental Services
     * 
     * @param rental The rental ID retrieved from &#x60;Retrieve Rental IDs&#x60; (optional)
     * @return ApiResponse&lt;Object&gt;
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
     </table>
     */
    public ApiResponse<Object> rentalRetrieveServicesWithHttpInfo(@javax.annotation.Nullable Integer rental) throws ApiException {
        okhttp3.Call localVarCall = rentalRetrieveServicesValidateBeforeCall(rental, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Retrieve Rental Services (asynchronously)
     * 
     * @param rental The rental ID retrieved from &#x60;Retrieve Rental IDs&#x60; (optional)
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
    public okhttp3.Call rentalRetrieveServicesAsync(@javax.annotation.Nullable Integer rental, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = rentalRetrieveServicesValidateBeforeCall(rental, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for rentalRetrieveStatus
     * @param rentalCode The retrieved rental code from the &#x60;Order rental&#x60; endpoint. (required)
     * @param _callback Callback for upload/download progress
     * @return Call to execute
     * @throws ApiException If fail to serialize the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
        <tr><td> 404 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call rentalRetrieveStatusCall(@javax.annotation.Nonnull String rentalCode, final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/rental/retrieve_status";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        if (rentalCode != null) {
            localVarFormParams.put("rental_code", rentalCode);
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

        String[] localVarAuthNames = new String[] { "bearerAuth" };
        return localVarApiClient.buildCall(basePath, localVarPath, "POST", localVarQueryParams, localVarCollectionQueryParams, localVarPostBody, localVarHeaderParams, localVarCookieParams, localVarFormParams, localVarAuthNames, _callback);
    }

    @SuppressWarnings("rawtypes")
    private okhttp3.Call rentalRetrieveStatusValidateBeforeCall(@javax.annotation.Nonnull String rentalCode, final ApiCallback _callback) throws ApiException {
        // verify the required parameter 'rentalCode' is set
        if (rentalCode == null) {
            throw new ApiException("Missing the required parameter 'rentalCode' when calling rentalRetrieveStatus(Async)");
        }

        return rentalRetrieveStatusCall(rentalCode, _callback);

    }

    /**
     * Retrieve Rental Status
     * Successful answers are cached for 3 seconds per rental, so polling faster than that returns the same data.
     * @param rentalCode The retrieved rental code from the &#x60;Order rental&#x60; endpoint. (required)
     * @return Object
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
        <tr><td> 404 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public Object rentalRetrieveStatus(@javax.annotation.Nonnull String rentalCode) throws ApiException {
        ApiResponse<Object> localVarResp = rentalRetrieveStatusWithHttpInfo(rentalCode);
        return localVarResp.getData();
    }

    /**
     * Retrieve Rental Status
     * Successful answers are cached for 3 seconds per rental, so polling faster than that returns the same data.
     * @param rentalCode The retrieved rental code from the &#x60;Order rental&#x60; endpoint. (required)
     * @return ApiResponse&lt;Object&gt;
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
        <tr><td> 404 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public ApiResponse<Object> rentalRetrieveStatusWithHttpInfo(@javax.annotation.Nonnull String rentalCode) throws ApiException {
        okhttp3.Call localVarCall = rentalRetrieveStatusValidateBeforeCall(rentalCode, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Retrieve Rental Status (asynchronously)
     * Successful answers are cached for 3 seconds per rental, so polling faster than that returns the same data.
     * @param rentalCode The retrieved rental code from the &#x60;Order rental&#x60; endpoint. (required)
     * @param _callback The callback to be executed when the API call finishes
     * @return The request call
     * @throws ApiException If fail to process the API call, e.g. serializing the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
        <tr><td> 404 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call rentalRetrieveStatusAsync(@javax.annotation.Nonnull String rentalCode, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = rentalRetrieveStatusValidateBeforeCall(rentalCode, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for rentalServicePrice
     * @param id The rental ID retrieved from &#x60;Retrieve Rental IDs&#x60; (required)
     * @param serviceId The service ID retrieved from &#x60;Retrieve Rental Services&#x60; (required)
     * @param _callback Callback for upload/download progress
     * @return Call to execute
     * @throws ApiException If fail to serialize the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call rentalServicePriceCall(@javax.annotation.Nonnull Integer id, @javax.annotation.Nonnull Integer serviceId, final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/rental/service_price";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        if (id != null) {
            localVarFormParams.put("id", id);
        }

        if (serviceId != null) {
            localVarFormParams.put("service_id", serviceId);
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

        String[] localVarAuthNames = new String[] { "bearerAuth" };
        return localVarApiClient.buildCall(basePath, localVarPath, "POST", localVarQueryParams, localVarCollectionQueryParams, localVarPostBody, localVarHeaderParams, localVarCookieParams, localVarFormParams, localVarAuthNames, _callback);
    }

    @SuppressWarnings("rawtypes")
    private okhttp3.Call rentalServicePriceValidateBeforeCall(@javax.annotation.Nonnull Integer id, @javax.annotation.Nonnull Integer serviceId, final ApiCallback _callback) throws ApiException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new ApiException("Missing the required parameter 'id' when calling rentalServicePrice(Async)");
        }

        // verify the required parameter 'serviceId' is set
        if (serviceId == null) {
            throw new ApiException("Missing the required parameter 'serviceId' when calling rentalServicePrice(Async)");
        }

        return rentalServicePriceCall(id, serviceId, _callback);

    }

    /**
     * Retrieve rental service price
     * Some rentals are bound to a single service. This returns the price of a rental for that service, with the custom pricing on your account applied.
     * @param id The rental ID retrieved from &#x60;Retrieve Rental IDs&#x60; (required)
     * @param serviceId The service ID retrieved from &#x60;Retrieve Rental Services&#x60; (required)
     * @return Object
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
     </table>
     */
    public Object rentalServicePrice(@javax.annotation.Nonnull Integer id, @javax.annotation.Nonnull Integer serviceId) throws ApiException {
        ApiResponse<Object> localVarResp = rentalServicePriceWithHttpInfo(id, serviceId);
        return localVarResp.getData();
    }

    /**
     * Retrieve rental service price
     * Some rentals are bound to a single service. This returns the price of a rental for that service, with the custom pricing on your account applied.
     * @param id The rental ID retrieved from &#x60;Retrieve Rental IDs&#x60; (required)
     * @param serviceId The service ID retrieved from &#x60;Retrieve Rental Services&#x60; (required)
     * @return ApiResponse&lt;Object&gt;
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
     </table>
     */
    public ApiResponse<Object> rentalServicePriceWithHttpInfo(@javax.annotation.Nonnull Integer id, @javax.annotation.Nonnull Integer serviceId) throws ApiException {
        okhttp3.Call localVarCall = rentalServicePriceValidateBeforeCall(id, serviceId, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Retrieve rental service price (asynchronously)
     * Some rentals are bound to a single service. This returns the price of a rental for that service, with the custom pricing on your account applied.
     * @param id The rental ID retrieved from &#x60;Retrieve Rental IDs&#x60; (required)
     * @param serviceId The service ID retrieved from &#x60;Retrieve Rental Services&#x60; (required)
     * @param _callback The callback to be executed when the API call finishes
     * @return The request call
     * @throws ApiException If fail to process the API call, e.g. serializing the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call rentalServicePriceAsync(@javax.annotation.Nonnull Integer id, @javax.annotation.Nonnull Integer serviceId, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = rentalServicePriceValidateBeforeCall(id, serviceId, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for rentalStock
     * @param id The rental ID retrieved from &#x60;Retrieve Rental IDs&#x60; (required)
     * @param days  (required)
     * @param serviceId  (optional)
     * @param _callback Callback for upload/download progress
     * @return Call to execute
     * @throws ApiException If fail to serialize the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call rentalStockCall(@javax.annotation.Nonnull Integer id, @javax.annotation.Nonnull Integer days, @javax.annotation.Nullable Integer serviceId, final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/rental/stock";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        if (id != null) {
            localVarFormParams.put("id", id);
        }

        if (days != null) {
            localVarFormParams.put("days", days);
        }

        if (serviceId != null) {
            localVarFormParams.put("service_id", serviceId);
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

        String[] localVarAuthNames = new String[] { "bearerAuth" };
        return localVarApiClient.buildCall(basePath, localVarPath, "POST", localVarQueryParams, localVarCollectionQueryParams, localVarPostBody, localVarHeaderParams, localVarCookieParams, localVarFormParams, localVarAuthNames, _callback);
    }

    @SuppressWarnings("rawtypes")
    private okhttp3.Call rentalStockValidateBeforeCall(@javax.annotation.Nonnull Integer id, @javax.annotation.Nonnull Integer days, @javax.annotation.Nullable Integer serviceId, final ApiCallback _callback) throws ApiException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new ApiException("Missing the required parameter 'id' when calling rentalStock(Async)");
        }

        // verify the required parameter 'days' is set
        if (days == null) {
            throw new ApiException("Missing the required parameter 'days' when calling rentalStock(Async)");
        }

        return rentalStockCall(id, days, serviceId, _callback);

    }

    /**
     * Retrieve Rental Stock
     * 
     * @param id The rental ID retrieved from &#x60;Retrieve Rental IDs&#x60; (required)
     * @param days  (required)
     * @param serviceId  (optional)
     * @return Object
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
     </table>
     */
    public Object rentalStock(@javax.annotation.Nonnull Integer id, @javax.annotation.Nonnull Integer days, @javax.annotation.Nullable Integer serviceId) throws ApiException {
        ApiResponse<Object> localVarResp = rentalStockWithHttpInfo(id, days, serviceId);
        return localVarResp.getData();
    }

    /**
     * Retrieve Rental Stock
     * 
     * @param id The rental ID retrieved from &#x60;Retrieve Rental IDs&#x60; (required)
     * @param days  (required)
     * @param serviceId  (optional)
     * @return ApiResponse&lt;Object&gt;
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
     </table>
     */
    public ApiResponse<Object> rentalStockWithHttpInfo(@javax.annotation.Nonnull Integer id, @javax.annotation.Nonnull Integer days, @javax.annotation.Nullable Integer serviceId) throws ApiException {
        okhttp3.Call localVarCall = rentalStockValidateBeforeCall(id, days, serviceId, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Retrieve Rental Stock (asynchronously)
     * 
     * @param id The rental ID retrieved from &#x60;Retrieve Rental IDs&#x60; (required)
     * @param days  (required)
     * @param serviceId  (optional)
     * @param _callback The callback to be executed when the API call finishes
     * @return The request call
     * @throws ApiException If fail to process the API call, e.g. serializing the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call rentalStockAsync(@javax.annotation.Nonnull Integer id, @javax.annotation.Nonnull Integer days, @javax.annotation.Nullable Integer serviceId, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = rentalStockValidateBeforeCall(id, days, serviceId, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
}
