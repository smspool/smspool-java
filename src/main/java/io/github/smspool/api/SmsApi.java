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

public class SmsApi {
    private ApiClient localVarApiClient;
    private int localHostIndex;
    private String localCustomBaseUrl;

    public SmsApi() {
        this(Configuration.getDefaultApiClient());
    }

    public SmsApi(ApiClient apiClient) {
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
     * Build call for purchaseSms
     * @param service The service or number retrieved from the &#x60;Service List&#x60; endpoint (required)
     * @param idempotencyKey  (optional)
     * @param country The country in ISO format or number retrieved from the &#x60;Country List&#x60; endpoint (optional)
     * @param pool The pool ID or name retrieved from the &#x60;Pool List&#x60; endpoint (optional). An unknown name answers 400 &#x60;INVALID_POOL&#x60;. (optional)
     * @param maxPrice The max price you are willing to pay per number (optional)
     * @param pricingOption Set to 0 if you&#39;d like the cheapest numbers, set to 1 for highest success rate (optional)
     * @param quantity Quantity of numbers ordered, 1 to 20. Must be a whole number. (optional)
     * @param areacode Areacodes you would like to include or exclude in JSON format (optional)
     * @param exclude Set exclude to 1 if you would like to exclude all listed area codes. (optional)
     * @param createToken Optional param; set to 1 if you&#39;d like to create a token link that anyone can access. (optional)
     * @param activationType Options: SMS, VOICE, FLASH. SMS will receive regular SMS, VOICE will receive phone calls that mentions the SMS and FLASH is for FLASH calls for verification. (optional)
     * @param carrier Options: 1 or 2. Pick a carrier (only works for pool Foxtrot US) (optional)
     * @param phonenumber In case you want to select a specific phone number to order. Digits with the country code; a leading +, spaces and dashes are ignored. (optional)
     * @param autoCountry Set to 1 to let SMSPool pick the country: every country with stock is scored on its expected success rate (estimated from the country&#39;s record across all services when the service has few orders there; weighed down when little stock backs it, minus a little per dollar) with a bonus for a local number, the country your request&#39;s IP resolves to; with pricing_option&#x3D;1 the cheapest country close to the best score wins. Ignored when country is sent. The response then carries auto_country with the chosen country and the reason. (optional)
     * @param response Set to &#x60;v2&#x60; for one response shape whatever the quantity: &#x60;{success, orders, failed, message}&#x60;. Leave out for the legacy shapes. (optional)
     * @param software  (optional)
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
        <tr><td> 422 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call purchaseSmsCall(@javax.annotation.Nonnull String service, @javax.annotation.Nullable String idempotencyKey, @javax.annotation.Nullable String country, @javax.annotation.Nullable String pool, @javax.annotation.Nullable BigDecimal maxPrice, @javax.annotation.Nullable Integer pricingOption, @javax.annotation.Nullable Integer quantity, @javax.annotation.Nullable String areacode, @javax.annotation.Nullable Integer exclude, @javax.annotation.Nullable Integer createToken, @javax.annotation.Nullable String activationType, @javax.annotation.Nullable Integer carrier, @javax.annotation.Nullable Integer phonenumber, @javax.annotation.Nullable Integer autoCountry, @javax.annotation.Nullable String response, @javax.annotation.Nullable Integer software, final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/purchase/sms";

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

        if (pricingOption != null) {
            localVarFormParams.put("pricing_option", pricingOption);
        }

        if (quantity != null) {
            localVarFormParams.put("quantity", quantity);
        }

        if (areacode != null) {
            localVarFormParams.put("areacode", areacode);
        }

        if (exclude != null) {
            localVarFormParams.put("exclude", exclude);
        }

        if (createToken != null) {
            localVarFormParams.put("create_token", createToken);
        }

        if (activationType != null) {
            localVarFormParams.put("activation_type", activationType);
        }

        if (carrier != null) {
            localVarFormParams.put("carrier", carrier);
        }

        if (phonenumber != null) {
            localVarFormParams.put("phonenumber", phonenumber);
        }

        if (autoCountry != null) {
            localVarFormParams.put("auto_country", autoCountry);
        }

        if (response != null) {
            localVarFormParams.put("response", response);
        }

        if (software != null) {
            localVarFormParams.put("software", software);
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
    private okhttp3.Call purchaseSmsValidateBeforeCall(@javax.annotation.Nonnull String service, @javax.annotation.Nullable String idempotencyKey, @javax.annotation.Nullable String country, @javax.annotation.Nullable String pool, @javax.annotation.Nullable BigDecimal maxPrice, @javax.annotation.Nullable Integer pricingOption, @javax.annotation.Nullable Integer quantity, @javax.annotation.Nullable String areacode, @javax.annotation.Nullable Integer exclude, @javax.annotation.Nullable Integer createToken, @javax.annotation.Nullable String activationType, @javax.annotation.Nullable Integer carrier, @javax.annotation.Nullable Integer phonenumber, @javax.annotation.Nullable Integer autoCountry, @javax.annotation.Nullable String response, @javax.annotation.Nullable Integer software, final ApiCallback _callback) throws ApiException {
        // verify the required parameter 'service' is set
        if (service == null) {
            throw new ApiException("Missing the required parameter 'service' when calling purchaseSms(Async)");
        }

        return purchaseSmsCall(service, idempotencyKey, country, pool, maxPrice, pricingOption, quantity, areacode, exclude, createToken, activationType, carrier, phonenumber, autoCountry, response, software, _callback);

    }

    /**
     * Order SMS
     * Orders one or more numbers for a service.  ### Response shapes  Without &#x60;response&#x3D;v2&#x60; the shape depends on &#x60;quantity&#x60;: one number returns the order object; several return a JSON array of order objects; if ordering stops part-way, an object with the orders bought so far under &#x60;\&quot;0\&quot;&#x60;, &#x60;\&quot;1\&quot;&#x60;, ... plus &#x60;message&#x60;.  With &#x60;response&#x3D;v2&#x60; every case returns the same object:  - &#x60;success&#x60;: 1 when every requested number was ordered, otherwise 0 - &#x60;orders&#x60;: the orders that were placed (may be empty) - &#x60;failed&#x60;: the error that stopped the request, as a one-element list (empty on success) - &#x60;message&#x60;: a summary - &#x60;auto_country&#x60;: only with &#x60;auto_country&#x3D;1&#x60;, the chosen country  &#x60;response&#x3D;v2&#x60; is ignored together with &#x60;create_token&#x3D;1&#x60;.  ### Pool  &#x60;pool&#x60; is a pool ID or name from the &#x60;Pool List&#x60; endpoint. A name that does not exist answers 400 with &#x60;type: INVALID_POOL&#x60;. Leave it out (or send it empty or &#x60;0&#x60;) for any pool.  ### Retrying safely  Send an &#x60;Idempotency-Key&#x60; header so a retry after a timeout cannot buy twice.
     * @param service The service or number retrieved from the &#x60;Service List&#x60; endpoint (required)
     * @param idempotencyKey  (optional)
     * @param country The country in ISO format or number retrieved from the &#x60;Country List&#x60; endpoint (optional)
     * @param pool The pool ID or name retrieved from the &#x60;Pool List&#x60; endpoint (optional). An unknown name answers 400 &#x60;INVALID_POOL&#x60;. (optional)
     * @param maxPrice The max price you are willing to pay per number (optional)
     * @param pricingOption Set to 0 if you&#39;d like the cheapest numbers, set to 1 for highest success rate (optional)
     * @param quantity Quantity of numbers ordered, 1 to 20. Must be a whole number. (optional)
     * @param areacode Areacodes you would like to include or exclude in JSON format (optional)
     * @param exclude Set exclude to 1 if you would like to exclude all listed area codes. (optional)
     * @param createToken Optional param; set to 1 if you&#39;d like to create a token link that anyone can access. (optional)
     * @param activationType Options: SMS, VOICE, FLASH. SMS will receive regular SMS, VOICE will receive phone calls that mentions the SMS and FLASH is for FLASH calls for verification. (optional)
     * @param carrier Options: 1 or 2. Pick a carrier (only works for pool Foxtrot US) (optional)
     * @param phonenumber In case you want to select a specific phone number to order. Digits with the country code; a leading +, spaces and dashes are ignored. (optional)
     * @param autoCountry Set to 1 to let SMSPool pick the country: every country with stock is scored on its expected success rate (estimated from the country&#39;s record across all services when the service has few orders there; weighed down when little stock backs it, minus a little per dollar) with a bonus for a local number, the country your request&#39;s IP resolves to; with pricing_option&#x3D;1 the cheapest country close to the best score wins. Ignored when country is sent. The response then carries auto_country with the chosen country and the reason. (optional)
     * @param response Set to &#x60;v2&#x60; for one response shape whatever the quantity: &#x60;{success, orders, failed, message}&#x60;. Leave out for the legacy shapes. (optional)
     * @param software  (optional)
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
        <tr><td> 422 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public Object purchaseSms(@javax.annotation.Nonnull String service, @javax.annotation.Nullable String idempotencyKey, @javax.annotation.Nullable String country, @javax.annotation.Nullable String pool, @javax.annotation.Nullable BigDecimal maxPrice, @javax.annotation.Nullable Integer pricingOption, @javax.annotation.Nullable Integer quantity, @javax.annotation.Nullable String areacode, @javax.annotation.Nullable Integer exclude, @javax.annotation.Nullable Integer createToken, @javax.annotation.Nullable String activationType, @javax.annotation.Nullable Integer carrier, @javax.annotation.Nullable Integer phonenumber, @javax.annotation.Nullable Integer autoCountry, @javax.annotation.Nullable String response, @javax.annotation.Nullable Integer software) throws ApiException {
        ApiResponse<Object> localVarResp = purchaseSmsWithHttpInfo(service, idempotencyKey, country, pool, maxPrice, pricingOption, quantity, areacode, exclude, createToken, activationType, carrier, phonenumber, autoCountry, response, software);
        return localVarResp.getData();
    }

    /**
     * Order SMS
     * Orders one or more numbers for a service.  ### Response shapes  Without &#x60;response&#x3D;v2&#x60; the shape depends on &#x60;quantity&#x60;: one number returns the order object; several return a JSON array of order objects; if ordering stops part-way, an object with the orders bought so far under &#x60;\&quot;0\&quot;&#x60;, &#x60;\&quot;1\&quot;&#x60;, ... plus &#x60;message&#x60;.  With &#x60;response&#x3D;v2&#x60; every case returns the same object:  - &#x60;success&#x60;: 1 when every requested number was ordered, otherwise 0 - &#x60;orders&#x60;: the orders that were placed (may be empty) - &#x60;failed&#x60;: the error that stopped the request, as a one-element list (empty on success) - &#x60;message&#x60;: a summary - &#x60;auto_country&#x60;: only with &#x60;auto_country&#x3D;1&#x60;, the chosen country  &#x60;response&#x3D;v2&#x60; is ignored together with &#x60;create_token&#x3D;1&#x60;.  ### Pool  &#x60;pool&#x60; is a pool ID or name from the &#x60;Pool List&#x60; endpoint. A name that does not exist answers 400 with &#x60;type: INVALID_POOL&#x60;. Leave it out (or send it empty or &#x60;0&#x60;) for any pool.  ### Retrying safely  Send an &#x60;Idempotency-Key&#x60; header so a retry after a timeout cannot buy twice.
     * @param service The service or number retrieved from the &#x60;Service List&#x60; endpoint (required)
     * @param idempotencyKey  (optional)
     * @param country The country in ISO format or number retrieved from the &#x60;Country List&#x60; endpoint (optional)
     * @param pool The pool ID or name retrieved from the &#x60;Pool List&#x60; endpoint (optional). An unknown name answers 400 &#x60;INVALID_POOL&#x60;. (optional)
     * @param maxPrice The max price you are willing to pay per number (optional)
     * @param pricingOption Set to 0 if you&#39;d like the cheapest numbers, set to 1 for highest success rate (optional)
     * @param quantity Quantity of numbers ordered, 1 to 20. Must be a whole number. (optional)
     * @param areacode Areacodes you would like to include or exclude in JSON format (optional)
     * @param exclude Set exclude to 1 if you would like to exclude all listed area codes. (optional)
     * @param createToken Optional param; set to 1 if you&#39;d like to create a token link that anyone can access. (optional)
     * @param activationType Options: SMS, VOICE, FLASH. SMS will receive regular SMS, VOICE will receive phone calls that mentions the SMS and FLASH is for FLASH calls for verification. (optional)
     * @param carrier Options: 1 or 2. Pick a carrier (only works for pool Foxtrot US) (optional)
     * @param phonenumber In case you want to select a specific phone number to order. Digits with the country code; a leading +, spaces and dashes are ignored. (optional)
     * @param autoCountry Set to 1 to let SMSPool pick the country: every country with stock is scored on its expected success rate (estimated from the country&#39;s record across all services when the service has few orders there; weighed down when little stock backs it, minus a little per dollar) with a bonus for a local number, the country your request&#39;s IP resolves to; with pricing_option&#x3D;1 the cheapest country close to the best score wins. Ignored when country is sent. The response then carries auto_country with the chosen country and the reason. (optional)
     * @param response Set to &#x60;v2&#x60; for one response shape whatever the quantity: &#x60;{success, orders, failed, message}&#x60;. Leave out for the legacy shapes. (optional)
     * @param software  (optional)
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
        <tr><td> 422 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public ApiResponse<Object> purchaseSmsWithHttpInfo(@javax.annotation.Nonnull String service, @javax.annotation.Nullable String idempotencyKey, @javax.annotation.Nullable String country, @javax.annotation.Nullable String pool, @javax.annotation.Nullable BigDecimal maxPrice, @javax.annotation.Nullable Integer pricingOption, @javax.annotation.Nullable Integer quantity, @javax.annotation.Nullable String areacode, @javax.annotation.Nullable Integer exclude, @javax.annotation.Nullable Integer createToken, @javax.annotation.Nullable String activationType, @javax.annotation.Nullable Integer carrier, @javax.annotation.Nullable Integer phonenumber, @javax.annotation.Nullable Integer autoCountry, @javax.annotation.Nullable String response, @javax.annotation.Nullable Integer software) throws ApiException {
        okhttp3.Call localVarCall = purchaseSmsValidateBeforeCall(service, idempotencyKey, country, pool, maxPrice, pricingOption, quantity, areacode, exclude, createToken, activationType, carrier, phonenumber, autoCountry, response, software, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Order SMS (asynchronously)
     * Orders one or more numbers for a service.  ### Response shapes  Without &#x60;response&#x3D;v2&#x60; the shape depends on &#x60;quantity&#x60;: one number returns the order object; several return a JSON array of order objects; if ordering stops part-way, an object with the orders bought so far under &#x60;\&quot;0\&quot;&#x60;, &#x60;\&quot;1\&quot;&#x60;, ... plus &#x60;message&#x60;.  With &#x60;response&#x3D;v2&#x60; every case returns the same object:  - &#x60;success&#x60;: 1 when every requested number was ordered, otherwise 0 - &#x60;orders&#x60;: the orders that were placed (may be empty) - &#x60;failed&#x60;: the error that stopped the request, as a one-element list (empty on success) - &#x60;message&#x60;: a summary - &#x60;auto_country&#x60;: only with &#x60;auto_country&#x3D;1&#x60;, the chosen country  &#x60;response&#x3D;v2&#x60; is ignored together with &#x60;create_token&#x3D;1&#x60;.  ### Pool  &#x60;pool&#x60; is a pool ID or name from the &#x60;Pool List&#x60; endpoint. A name that does not exist answers 400 with &#x60;type: INVALID_POOL&#x60;. Leave it out (or send it empty or &#x60;0&#x60;) for any pool.  ### Retrying safely  Send an &#x60;Idempotency-Key&#x60; header so a retry after a timeout cannot buy twice.
     * @param service The service or number retrieved from the &#x60;Service List&#x60; endpoint (required)
     * @param idempotencyKey  (optional)
     * @param country The country in ISO format or number retrieved from the &#x60;Country List&#x60; endpoint (optional)
     * @param pool The pool ID or name retrieved from the &#x60;Pool List&#x60; endpoint (optional). An unknown name answers 400 &#x60;INVALID_POOL&#x60;. (optional)
     * @param maxPrice The max price you are willing to pay per number (optional)
     * @param pricingOption Set to 0 if you&#39;d like the cheapest numbers, set to 1 for highest success rate (optional)
     * @param quantity Quantity of numbers ordered, 1 to 20. Must be a whole number. (optional)
     * @param areacode Areacodes you would like to include or exclude in JSON format (optional)
     * @param exclude Set exclude to 1 if you would like to exclude all listed area codes. (optional)
     * @param createToken Optional param; set to 1 if you&#39;d like to create a token link that anyone can access. (optional)
     * @param activationType Options: SMS, VOICE, FLASH. SMS will receive regular SMS, VOICE will receive phone calls that mentions the SMS and FLASH is for FLASH calls for verification. (optional)
     * @param carrier Options: 1 or 2. Pick a carrier (only works for pool Foxtrot US) (optional)
     * @param phonenumber In case you want to select a specific phone number to order. Digits with the country code; a leading +, spaces and dashes are ignored. (optional)
     * @param autoCountry Set to 1 to let SMSPool pick the country: every country with stock is scored on its expected success rate (estimated from the country&#39;s record across all services when the service has few orders there; weighed down when little stock backs it, minus a little per dollar) with a bonus for a local number, the country your request&#39;s IP resolves to; with pricing_option&#x3D;1 the cheapest country close to the best score wins. Ignored when country is sent. The response then carries auto_country with the chosen country and the reason. (optional)
     * @param response Set to &#x60;v2&#x60; for one response shape whatever the quantity: &#x60;{success, orders, failed, message}&#x60;. Leave out for the legacy shapes. (optional)
     * @param software  (optional)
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
        <tr><td> 422 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call purchaseSmsAsync(@javax.annotation.Nonnull String service, @javax.annotation.Nullable String idempotencyKey, @javax.annotation.Nullable String country, @javax.annotation.Nullable String pool, @javax.annotation.Nullable BigDecimal maxPrice, @javax.annotation.Nullable Integer pricingOption, @javax.annotation.Nullable Integer quantity, @javax.annotation.Nullable String areacode, @javax.annotation.Nullable Integer exclude, @javax.annotation.Nullable Integer createToken, @javax.annotation.Nullable String activationType, @javax.annotation.Nullable Integer carrier, @javax.annotation.Nullable Integer phonenumber, @javax.annotation.Nullable Integer autoCountry, @javax.annotation.Nullable String response, @javax.annotation.Nullable Integer software, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = purchaseSmsValidateBeforeCall(service, idempotencyKey, country, pool, maxPrice, pricingOption, quantity, areacode, exclude, createToken, activationType, carrier, phonenumber, autoCountry, response, software, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for requestActive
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
    public okhttp3.Call requestActiveCall(final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/request/active";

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
    private okhttp3.Call requestActiveValidateBeforeCall(final ApiCallback _callback) throws ApiException {
        return requestActiveCall(_callback);

    }

    /**
     * Active orders
     * The recommended endpoint to retrieve your current active orders, this will display all your orders at the same time. We recommend using this endpoint to iterate through your active orders to retrieve your SMS messages.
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
    public Object requestActive() throws ApiException {
        ApiResponse<Object> localVarResp = requestActiveWithHttpInfo();
        return localVarResp.getData();
    }

    /**
     * Active orders
     * The recommended endpoint to retrieve your current active orders, this will display all your orders at the same time. We recommend using this endpoint to iterate through your active orders to retrieve your SMS messages.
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
    public ApiResponse<Object> requestActiveWithHttpInfo() throws ApiException {
        okhttp3.Call localVarCall = requestActiveValidateBeforeCall(null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Active orders (asynchronously)
     * The recommended endpoint to retrieve your current active orders, this will display all your orders at the same time. We recommend using this endpoint to iterate through your active orders to retrieve your SMS messages.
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
    public okhttp3.Call requestActiveAsync(final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = requestActiveValidateBeforeCall(_callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for requestArchive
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
    public okhttp3.Call requestArchiveCall(final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/request/archive";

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
    private okhttp3.Call requestArchiveValidateBeforeCall(final ApiCallback _callback) throws ApiException {
        return requestArchiveCall(_callback);

    }

    /**
     * Archive all orders
     * This API endpoint is used to archive a request in the SMS Pool system. The HTTP POST request should be sent to &#x60;https://api.smspool.net/request/archive&#x60;.  ### Request Parameters  The \\&#x60;key\\&#x60; parameter is required for this endpoint, this is your API key.  ### Response  The response for this API endpoint will have a status code of 200, indicating a successful request. The response body will be in JSON format and will contain the following properties:  - &#x60;success&#x60; (integer): A flag indicating the success of the request. A value of 0 indicates failure. - &#x60;message&#x60; (string): An optional message providing additional information about the request. In this case, the message is empty.       Please note that the response may contain additional properties not mentioned here, but they can be ignored for the purpose of this documentation.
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
    public Object requestArchive() throws ApiException {
        ApiResponse<Object> localVarResp = requestArchiveWithHttpInfo();
        return localVarResp.getData();
    }

    /**
     * Archive all orders
     * This API endpoint is used to archive a request in the SMS Pool system. The HTTP POST request should be sent to &#x60;https://api.smspool.net/request/archive&#x60;.  ### Request Parameters  The \\&#x60;key\\&#x60; parameter is required for this endpoint, this is your API key.  ### Response  The response for this API endpoint will have a status code of 200, indicating a successful request. The response body will be in JSON format and will contain the following properties:  - &#x60;success&#x60; (integer): A flag indicating the success of the request. A value of 0 indicates failure. - &#x60;message&#x60; (string): An optional message providing additional information about the request. In this case, the message is empty.       Please note that the response may contain additional properties not mentioned here, but they can be ignored for the purpose of this documentation.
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
    public ApiResponse<Object> requestArchiveWithHttpInfo() throws ApiException {
        okhttp3.Call localVarCall = requestArchiveValidateBeforeCall(null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Archive all orders (asynchronously)
     * This API endpoint is used to archive a request in the SMS Pool system. The HTTP POST request should be sent to &#x60;https://api.smspool.net/request/archive&#x60;.  ### Request Parameters  The \\&#x60;key\\&#x60; parameter is required for this endpoint, this is your API key.  ### Response  The response for this API endpoint will have a status code of 200, indicating a successful request. The response body will be in JSON format and will contain the following properties:  - &#x60;success&#x60; (integer): A flag indicating the success of the request. A value of 0 indicates failure. - &#x60;message&#x60; (string): An optional message providing additional information about the request. In this case, the message is empty.       Please note that the response may contain additional properties not mentioned here, but they can be ignored for the purpose of this documentation.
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
    public okhttp3.Call requestArchiveAsync(final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = requestArchiveValidateBeforeCall(_callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for requestAreacodes
     * @param service The service or number retrieved from the &#x60;Service List&#x60; endpoint (required)
     * @param country The country in ISO format or number retrieved from the &#x60;Country List&#x60; endpoint (required)
     * @param pool The pool or number retrieved from the &#x60;Pool List&#x60; endpoint (optional) (required)
     * @param _callback Callback for upload/download progress
     * @return Call to execute
     * @throws ApiException If fail to serialize the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> JSON response </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call requestAreacodesCall(@javax.annotation.Nonnull String service, @javax.annotation.Nonnull String country, @javax.annotation.Nonnull String pool, final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/request/areacodes";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        if (service != null) {
            localVarFormParams.put("service", service);
        }

        if (country != null) {
            localVarFormParams.put("country", country);
        }

        if (pool != null) {
            localVarFormParams.put("pool", pool);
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
    private okhttp3.Call requestAreacodesValidateBeforeCall(@javax.annotation.Nonnull String service, @javax.annotation.Nonnull String country, @javax.annotation.Nonnull String pool, final ApiCallback _callback) throws ApiException {
        // verify the required parameter 'service' is set
        if (service == null) {
            throw new ApiException("Missing the required parameter 'service' when calling requestAreacodes(Async)");
        }

        // verify the required parameter 'country' is set
        if (country == null) {
            throw new ApiException("Missing the required parameter 'country' when calling requestAreacodes(Async)");
        }

        // verify the required parameter 'pool' is set
        if (pool == null) {
            throw new ApiException("Missing the required parameter 'pool' when calling requestAreacodes(Async)");
        }

        return requestAreacodesCall(service, country, pool, _callback);

    }

    /**
     * Request available areacodes
     * 
     * @param service The service or number retrieved from the &#x60;Service List&#x60; endpoint (required)
     * @param country The country in ISO format or number retrieved from the &#x60;Country List&#x60; endpoint (required)
     * @param pool The pool or number retrieved from the &#x60;Pool List&#x60; endpoint (optional) (required)
     * @return Object
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> JSON response </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
     </table>
     */
    public Object requestAreacodes(@javax.annotation.Nonnull String service, @javax.annotation.Nonnull String country, @javax.annotation.Nonnull String pool) throws ApiException {
        ApiResponse<Object> localVarResp = requestAreacodesWithHttpInfo(service, country, pool);
        return localVarResp.getData();
    }

    /**
     * Request available areacodes
     * 
     * @param service The service or number retrieved from the &#x60;Service List&#x60; endpoint (required)
     * @param country The country in ISO format or number retrieved from the &#x60;Country List&#x60; endpoint (required)
     * @param pool The pool or number retrieved from the &#x60;Pool List&#x60; endpoint (optional) (required)
     * @return ApiResponse&lt;Object&gt;
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> JSON response </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
     </table>
     */
    public ApiResponse<Object> requestAreacodesWithHttpInfo(@javax.annotation.Nonnull String service, @javax.annotation.Nonnull String country, @javax.annotation.Nonnull String pool) throws ApiException {
        okhttp3.Call localVarCall = requestAreacodesValidateBeforeCall(service, country, pool, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Request available areacodes (asynchronously)
     * 
     * @param service The service or number retrieved from the &#x60;Service List&#x60; endpoint (required)
     * @param country The country in ISO format or number retrieved from the &#x60;Country List&#x60; endpoint (required)
     * @param pool The pool or number retrieved from the &#x60;Pool List&#x60; endpoint (optional) (required)
     * @param _callback The callback to be executed when the API call finishes
     * @return The request call
     * @throws ApiException If fail to process the API call, e.g. serializing the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> JSON response </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call requestAreacodesAsync(@javax.annotation.Nonnull String service, @javax.annotation.Nonnull String country, @javax.annotation.Nonnull String pool, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = requestAreacodesValidateBeforeCall(service, country, pool, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for requestHistory
     * @param start Which row you&#39;d like to start from (optional)
     * @param length Max length of all rows (optional)
     * @param search Search query for phone number, order_code, service or country (optional)
     * @param _callback Callback for upload/download progress
     * @return Call to execute
     * @throws ApiException If fail to serialize the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call requestHistoryCall(@javax.annotation.Nullable Integer start, @javax.annotation.Nullable Integer length, @javax.annotation.Nullable String search, final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/request/history";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        if (start != null) {
            localVarFormParams.put("start", start);
        }

        if (length != null) {
            localVarFormParams.put("length", length);
        }

        if (search != null) {
            localVarFormParams.put("search", search);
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
    private okhttp3.Call requestHistoryValidateBeforeCall(@javax.annotation.Nullable Integer start, @javax.annotation.Nullable Integer length, @javax.annotation.Nullable String search, final ApiCallback _callback) throws ApiException {
        return requestHistoryCall(start, length, search, _callback);

    }

    /**
     * Order History
     * This API endpoint is used to retrieve the history of SMS requests. It is an HTTP POST request that should be made to the following URL: &#x60;https://api.smspool.net/request/history&#x60;.  The request requires the \\&#x60;key\\&#x60; parameter which is your API key.  The response returned by the API is a JSON array. Each element in the array represents a historical SMS request and contains the following properties:  - &#x60;cost&#x60;: The cost of the SMS request. - &#x60;order_code&#x60;: The order code associated with the SMS request. - &#x60;phonenumber&#x60;: The phone number to which the SMS was sent. - &#x60;code&#x60;: The code associated with the SMS request. - &#x60;full_code&#x60;: The full code associated with the SMS request. - &#x60;short_name&#x60;: The short name associated with the SMS request. - &#x60;service&#x60;: The service associated with the SMS request. - &#x60;status&#x60;: The status of the SMS request. - &#x60;pool&#x60;: The pool associated with the SMS request. - &#x60;timestamp&#x60;: The timestamp of the SMS request. - &#x60;completed_on&#x60;: The completion date of the SMS request. - &#x60;expiry&#x60;: The expiry time of the SMS request. - &#x60;time_left&#x60;: The time left for the SMS request to expire.       Please note that the values for the properties are not provided in the response example, so they may be empty or null.  The last execution of this API request returned a response with a status code of 200, indicating a successful execution. The response body contained an array of SMS request history objects.  Please refer to the API documentation for more details on how to use this endpoint and interpret the response.
     * @param start Which row you&#39;d like to start from (optional)
     * @param length Max length of all rows (optional)
     * @param search Search query for phone number, order_code, service or country (optional)
     * @return Object
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public Object requestHistory(@javax.annotation.Nullable Integer start, @javax.annotation.Nullable Integer length, @javax.annotation.Nullable String search) throws ApiException {
        ApiResponse<Object> localVarResp = requestHistoryWithHttpInfo(start, length, search);
        return localVarResp.getData();
    }

    /**
     * Order History
     * This API endpoint is used to retrieve the history of SMS requests. It is an HTTP POST request that should be made to the following URL: &#x60;https://api.smspool.net/request/history&#x60;.  The request requires the \\&#x60;key\\&#x60; parameter which is your API key.  The response returned by the API is a JSON array. Each element in the array represents a historical SMS request and contains the following properties:  - &#x60;cost&#x60;: The cost of the SMS request. - &#x60;order_code&#x60;: The order code associated with the SMS request. - &#x60;phonenumber&#x60;: The phone number to which the SMS was sent. - &#x60;code&#x60;: The code associated with the SMS request. - &#x60;full_code&#x60;: The full code associated with the SMS request. - &#x60;short_name&#x60;: The short name associated with the SMS request. - &#x60;service&#x60;: The service associated with the SMS request. - &#x60;status&#x60;: The status of the SMS request. - &#x60;pool&#x60;: The pool associated with the SMS request. - &#x60;timestamp&#x60;: The timestamp of the SMS request. - &#x60;completed_on&#x60;: The completion date of the SMS request. - &#x60;expiry&#x60;: The expiry time of the SMS request. - &#x60;time_left&#x60;: The time left for the SMS request to expire.       Please note that the values for the properties are not provided in the response example, so they may be empty or null.  The last execution of this API request returned a response with a status code of 200, indicating a successful execution. The response body contained an array of SMS request history objects.  Please refer to the API documentation for more details on how to use this endpoint and interpret the response.
     * @param start Which row you&#39;d like to start from (optional)
     * @param length Max length of all rows (optional)
     * @param search Search query for phone number, order_code, service or country (optional)
     * @return ApiResponse&lt;Object&gt;
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public ApiResponse<Object> requestHistoryWithHttpInfo(@javax.annotation.Nullable Integer start, @javax.annotation.Nullable Integer length, @javax.annotation.Nullable String search) throws ApiException {
        okhttp3.Call localVarCall = requestHistoryValidateBeforeCall(start, length, search, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Order History (asynchronously)
     * This API endpoint is used to retrieve the history of SMS requests. It is an HTTP POST request that should be made to the following URL: &#x60;https://api.smspool.net/request/history&#x60;.  The request requires the \\&#x60;key\\&#x60; parameter which is your API key.  The response returned by the API is a JSON array. Each element in the array represents a historical SMS request and contains the following properties:  - &#x60;cost&#x60;: The cost of the SMS request. - &#x60;order_code&#x60;: The order code associated with the SMS request. - &#x60;phonenumber&#x60;: The phone number to which the SMS was sent. - &#x60;code&#x60;: The code associated with the SMS request. - &#x60;full_code&#x60;: The full code associated with the SMS request. - &#x60;short_name&#x60;: The short name associated with the SMS request. - &#x60;service&#x60;: The service associated with the SMS request. - &#x60;status&#x60;: The status of the SMS request. - &#x60;pool&#x60;: The pool associated with the SMS request. - &#x60;timestamp&#x60;: The timestamp of the SMS request. - &#x60;completed_on&#x60;: The completion date of the SMS request. - &#x60;expiry&#x60;: The expiry time of the SMS request. - &#x60;time_left&#x60;: The time left for the SMS request to expire.       Please note that the values for the properties are not provided in the response example, so they may be empty or null.  The last execution of this API request returned a response with a status code of 200, indicating a successful execution. The response body contained an array of SMS request history objects.  Please refer to the API documentation for more details on how to use this endpoint and interpret the response.
     * @param start Which row you&#39;d like to start from (optional)
     * @param length Max length of all rows (optional)
     * @param search Search query for phone number, order_code, service or country (optional)
     * @param _callback The callback to be executed when the API call finishes
     * @return The request call
     * @throws ApiException If fail to process the API call, e.g. serializing the request body object
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call requestHistoryAsync(@javax.annotation.Nullable Integer start, @javax.annotation.Nullable Integer length, @javax.annotation.Nullable String search, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = requestHistoryValidateBeforeCall(start, length, search, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for requestHistorySearch
     * @param search The search term, as typed into the order history&#39;s search box. At most 32 characters. (required)
     * @param cursor &#x60;next&#x60; from the previous call. Leave out for the first call. (optional)
     * @param limit Matches per call, 1 to 500 (default 100). (optional)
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
        <tr><td> 422 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call requestHistorySearchCall(@javax.annotation.Nonnull String search, @javax.annotation.Nullable String cursor, @javax.annotation.Nullable Integer limit, final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/request/history_search";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        if (search != null) {
            localVarFormParams.put("search", search);
        }

        if (cursor != null) {
            localVarFormParams.put("cursor", cursor);
        }

        if (limit != null) {
            localVarFormParams.put("limit", limit);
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
    private okhttp3.Call requestHistorySearchValidateBeforeCall(@javax.annotation.Nonnull String search, @javax.annotation.Nullable String cursor, @javax.annotation.Nullable Integer limit, final ApiCallback _callback) throws ApiException {
        // verify the required parameter 'search' is set
        if (search == null) {
            throw new ApiException("Missing the required parameter 'search' when calling requestHistorySearch(Async)");
        }

        return requestHistorySearchCall(search, cursor, limit, _callback);

    }

    /**
     * Search order history
     * One step of a search through your order history, newest orders first. Each call reads a bounded slice of your orders and returns the matches in it plus &#x60;next&#x60;. Pass &#x60;next&#x60; back as &#x60;cursor&#x60; to continue; the search is complete when &#x60;next&#x60; is &#x60;null&#x60;. A call can return no matches and still have a &#x60;next&#x60;.
     * @param search The search term, as typed into the order history&#39;s search box. At most 32 characters. (required)
     * @param cursor &#x60;next&#x60; from the previous call. Leave out for the first call. (optional)
     * @param limit Matches per call, 1 to 500 (default 100). (optional)
     * @return Object
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
        <tr><td> 422 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public Object requestHistorySearch(@javax.annotation.Nonnull String search, @javax.annotation.Nullable String cursor, @javax.annotation.Nullable Integer limit) throws ApiException {
        ApiResponse<Object> localVarResp = requestHistorySearchWithHttpInfo(search, cursor, limit);
        return localVarResp.getData();
    }

    /**
     * Search order history
     * One step of a search through your order history, newest orders first. Each call reads a bounded slice of your orders and returns the matches in it plus &#x60;next&#x60;. Pass &#x60;next&#x60; back as &#x60;cursor&#x60; to continue; the search is complete when &#x60;next&#x60; is &#x60;null&#x60;. A call can return no matches and still have a &#x60;next&#x60;.
     * @param search The search term, as typed into the order history&#39;s search box. At most 32 characters. (required)
     * @param cursor &#x60;next&#x60; from the previous call. Leave out for the first call. (optional)
     * @param limit Matches per call, 1 to 500 (default 100). (optional)
     * @return ApiResponse&lt;Object&gt;
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
        <tr><td> 401 </td><td> Malformed API key </td><td>  -  </td></tr>
        <tr><td> 403 </td><td> Unknown or revoked API key </td><td>  -  </td></tr>
        <tr><td> 422 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public ApiResponse<Object> requestHistorySearchWithHttpInfo(@javax.annotation.Nonnull String search, @javax.annotation.Nullable String cursor, @javax.annotation.Nullable Integer limit) throws ApiException {
        okhttp3.Call localVarCall = requestHistorySearchValidateBeforeCall(search, cursor, limit, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Search order history (asynchronously)
     * One step of a search through your order history, newest orders first. Each call reads a bounded slice of your orders and returns the matches in it plus &#x60;next&#x60;. Pass &#x60;next&#x60; back as &#x60;cursor&#x60; to continue; the search is complete when &#x60;next&#x60; is &#x60;null&#x60;. A call can return no matches and still have a &#x60;next&#x60;.
     * @param search The search term, as typed into the order history&#39;s search box. At most 32 characters. (required)
     * @param cursor &#x60;next&#x60; from the previous call. Leave out for the first call. (optional)
     * @param limit Matches per call, 1 to 500 (default 100). (optional)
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
        <tr><td> 422 </td><td> Error </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call requestHistorySearchAsync(@javax.annotation.Nonnull String search, @javax.annotation.Nullable String cursor, @javax.annotation.Nullable Integer limit, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = requestHistorySearchValidateBeforeCall(search, cursor, limit, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for smsActivate
     * @param orderid  (required)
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
    public okhttp3.Call smsActivateCall(@javax.annotation.Nonnull String orderid, final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/sms/activate";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        if (orderid != null) {
            localVarFormParams.put("orderid", orderid);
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
    private okhttp3.Call smsActivateValidateBeforeCall(@javax.annotation.Nonnull String orderid, final ApiCallback _callback) throws ApiException {
        // verify the required parameter 'orderid' is set
        if (orderid == null) {
            throw new ApiException("Missing the required parameter 'orderid' when calling smsActivate(Async)");
        }

        return smsActivateCall(orderid, _callback);

    }

    /**
     * Activate SMS
     * This endpoint will forcefully activate an SMS to set it available for future resends, please keep in mind that these orders are NOT eligible for a refund after activating them.
     * @param orderid  (required)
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
    public Object smsActivate(@javax.annotation.Nonnull String orderid) throws ApiException {
        ApiResponse<Object> localVarResp = smsActivateWithHttpInfo(orderid);
        return localVarResp.getData();
    }

    /**
     * Activate SMS
     * This endpoint will forcefully activate an SMS to set it available for future resends, please keep in mind that these orders are NOT eligible for a refund after activating them.
     * @param orderid  (required)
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
    public ApiResponse<Object> smsActivateWithHttpInfo(@javax.annotation.Nonnull String orderid) throws ApiException {
        okhttp3.Call localVarCall = smsActivateValidateBeforeCall(orderid, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Activate SMS (asynchronously)
     * This endpoint will forcefully activate an SMS to set it available for future resends, please keep in mind that these orders are NOT eligible for a refund after activating them.
     * @param orderid  (required)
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
    public okhttp3.Call smsActivateAsync(@javax.annotation.Nonnull String orderid, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = smsActivateValidateBeforeCall(orderid, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for smsAllStock
     * @param country Country retrieved from &#39;&#39;Country list\\\&quot; endpoint (optional) (optional)
     * @param service Service retrieved from &#39;&#39;Service list\\\&quot; endpoint (optional) (optional)
     * @param pool Pool retrieved from &#39;&#39;Pool list\\\&quot; endpoint (optional) (optional)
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
    public okhttp3.Call smsAllStockCall(@javax.annotation.Nullable String country, @javax.annotation.Nullable String service, @javax.annotation.Nullable String pool, final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/sms/all_stock";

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
    private okhttp3.Call smsAllStockValidateBeforeCall(@javax.annotation.Nullable String country, @javax.annotation.Nullable String service, @javax.annotation.Nullable String pool, final ApiCallback _callback) throws ApiException {
        return smsAllStockCall(country, service, pool, _callback);

    }

    /**
     * One-time stock for all services
     * Retrieves the one-time SMS stock for every country, service and pool, optionally filtered by &#x60;country&#x60;, &#x60;service&#x60; and &#x60;pool&#x60;. The API key is optional.  The unfiltered list is large and rebuilt once a minute. It is sent with &#x60;ETag&#x60;, &#x60;Last-Modified&#x60; and &#x60;Cache-Control&#x60; headers: send &#x60;If-None-Match&#x60; (or &#x60;If-Modified-Since&#x60;) with your next request and you get &#x60;304 Not Modified&#x60; with no body while the list has not changed.
     * @param country Country retrieved from &#39;&#39;Country list\\\&quot; endpoint (optional) (optional)
     * @param service Service retrieved from &#39;&#39;Service list\\\&quot; endpoint (optional) (optional)
     * @param pool Pool retrieved from &#39;&#39;Pool list\\\&quot; endpoint (optional) (optional)
     * @return Object
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
     </table>
     */
    public Object smsAllStock(@javax.annotation.Nullable String country, @javax.annotation.Nullable String service, @javax.annotation.Nullable String pool) throws ApiException {
        ApiResponse<Object> localVarResp = smsAllStockWithHttpInfo(country, service, pool);
        return localVarResp.getData();
    }

    /**
     * One-time stock for all services
     * Retrieves the one-time SMS stock for every country, service and pool, optionally filtered by &#x60;country&#x60;, &#x60;service&#x60; and &#x60;pool&#x60;. The API key is optional.  The unfiltered list is large and rebuilt once a minute. It is sent with &#x60;ETag&#x60;, &#x60;Last-Modified&#x60; and &#x60;Cache-Control&#x60; headers: send &#x60;If-None-Match&#x60; (or &#x60;If-Modified-Since&#x60;) with your next request and you get &#x60;304 Not Modified&#x60; with no body while the list has not changed.
     * @param country Country retrieved from &#39;&#39;Country list\\\&quot; endpoint (optional) (optional)
     * @param service Service retrieved from &#39;&#39;Service list\\\&quot; endpoint (optional) (optional)
     * @param pool Pool retrieved from &#39;&#39;Pool list\\\&quot; endpoint (optional) (optional)
     * @return ApiResponse&lt;Object&gt;
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
     </table>
     */
    public ApiResponse<Object> smsAllStockWithHttpInfo(@javax.annotation.Nullable String country, @javax.annotation.Nullable String service, @javax.annotation.Nullable String pool) throws ApiException {
        okhttp3.Call localVarCall = smsAllStockValidateBeforeCall(country, service, pool, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * One-time stock for all services (asynchronously)
     * Retrieves the one-time SMS stock for every country, service and pool, optionally filtered by &#x60;country&#x60;, &#x60;service&#x60; and &#x60;pool&#x60;. The API key is optional.  The unfiltered list is large and rebuilt once a minute. It is sent with &#x60;ETag&#x60;, &#x60;Last-Modified&#x60; and &#x60;Cache-Control&#x60; headers: send &#x60;If-None-Match&#x60; (or &#x60;If-Modified-Since&#x60;) with your next request and you get &#x60;304 Not Modified&#x60; with no body while the list has not changed.
     * @param country Country retrieved from &#39;&#39;Country list\\\&quot; endpoint (optional) (optional)
     * @param service Service retrieved from &#39;&#39;Service list\\\&quot; endpoint (optional) (optional)
     * @param pool Pool retrieved from &#39;&#39;Pool list\\\&quot; endpoint (optional) (optional)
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
    public okhttp3.Call smsAllStockAsync(@javax.annotation.Nullable String country, @javax.annotation.Nullable String service, @javax.annotation.Nullable String pool, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = smsAllStockValidateBeforeCall(country, service, pool, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for smsArchive
     * @param orderid The order code from the &#x60;Order SMS&#x60; endpoint. (required)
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
    public okhttp3.Call smsArchiveCall(@javax.annotation.Nonnull String orderid, final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/sms/archive";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        if (orderid != null) {
            localVarFormParams.put("orderid", orderid);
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
    private okhttp3.Call smsArchiveValidateBeforeCall(@javax.annotation.Nonnull String orderid, final ApiCallback _callback) throws ApiException {
        // verify the required parameter 'orderid' is set
        if (orderid == null) {
            throw new ApiException("Missing the required parameter 'orderid' when calling smsArchive(Async)");
        }

        return smsArchiveCall(orderid, _callback);

    }

    /**
     * Archive one order
     * Removes one finished order from your active orders. Nothing is refunded and the order stays in your history; &#x60;/sms/unarchive&#x60; brings it back. An order that is still waiting for an SMS cannot be archived: cancel it with &#x60;/sms/cancel&#x60; instead.
     * @param orderid The order code from the &#x60;Order SMS&#x60; endpoint. (required)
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
    public Object smsArchive(@javax.annotation.Nonnull String orderid) throws ApiException {
        ApiResponse<Object> localVarResp = smsArchiveWithHttpInfo(orderid);
        return localVarResp.getData();
    }

    /**
     * Archive one order
     * Removes one finished order from your active orders. Nothing is refunded and the order stays in your history; &#x60;/sms/unarchive&#x60; brings it back. An order that is still waiting for an SMS cannot be archived: cancel it with &#x60;/sms/cancel&#x60; instead.
     * @param orderid The order code from the &#x60;Order SMS&#x60; endpoint. (required)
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
    public ApiResponse<Object> smsArchiveWithHttpInfo(@javax.annotation.Nonnull String orderid) throws ApiException {
        okhttp3.Call localVarCall = smsArchiveValidateBeforeCall(orderid, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Archive one order (asynchronously)
     * Removes one finished order from your active orders. Nothing is refunded and the order stays in your history; &#x60;/sms/unarchive&#x60; brings it back. An order that is still waiting for an SMS cannot be archived: cancel it with &#x60;/sms/cancel&#x60; instead.
     * @param orderid The order code from the &#x60;Order SMS&#x60; endpoint. (required)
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
    public okhttp3.Call smsArchiveAsync(@javax.annotation.Nonnull String orderid, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = smsArchiveValidateBeforeCall(orderid, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for smsCancel
     * @param orderid  (optional)
     * @param orderids  (optional)
     * @param expiry  (optional)
     * @param ban  (optional)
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
    public okhttp3.Call smsCancelCall(@javax.annotation.Nullable String orderid, @javax.annotation.Nullable String orderids, @javax.annotation.Nullable Integer expiry, @javax.annotation.Nullable Integer ban, final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/sms/cancel";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        if (orderid != null) {
            localVarFormParams.put("orderid", orderid);
        }

        if (orderids != null) {
            localVarFormParams.put("orderids", orderids);
        }

        if (expiry != null) {
            localVarFormParams.put("expiry", expiry);
        }

        if (ban != null) {
            localVarFormParams.put("ban", ban);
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
    private okhttp3.Call smsCancelValidateBeforeCall(@javax.annotation.Nullable String orderid, @javax.annotation.Nullable String orderids, @javax.annotation.Nullable Integer expiry, @javax.annotation.Nullable Integer ban, final ApiCallback _callback) throws ApiException {
        return smsCancelCall(orderid, orderids, expiry, ban, _callback);

    }

    /**
     * Cancel SMS
     * Cancels an order. An order that has not received a code is cancelled and refunded. An order that already has its code cannot be refunded; it is only archived (removed from your active orders).  Both answer &#x60;success: 1&#x60;; &#x60;action&#x60; tells them apart: &#x60;refunded&#x60; or &#x60;archived&#x60;.  Send &#x60;orderids&#x60; (comma-separated, at most 100) to cancel several orders at once; the response then lists one result per order under &#x60;results&#x60;.
     * @param orderid  (optional)
     * @param orderids  (optional)
     * @param expiry  (optional)
     * @param ban  (optional)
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
    public Object smsCancel(@javax.annotation.Nullable String orderid, @javax.annotation.Nullable String orderids, @javax.annotation.Nullable Integer expiry, @javax.annotation.Nullable Integer ban) throws ApiException {
        ApiResponse<Object> localVarResp = smsCancelWithHttpInfo(orderid, orderids, expiry, ban);
        return localVarResp.getData();
    }

    /**
     * Cancel SMS
     * Cancels an order. An order that has not received a code is cancelled and refunded. An order that already has its code cannot be refunded; it is only archived (removed from your active orders).  Both answer &#x60;success: 1&#x60;; &#x60;action&#x60; tells them apart: &#x60;refunded&#x60; or &#x60;archived&#x60;.  Send &#x60;orderids&#x60; (comma-separated, at most 100) to cancel several orders at once; the response then lists one result per order under &#x60;results&#x60;.
     * @param orderid  (optional)
     * @param orderids  (optional)
     * @param expiry  (optional)
     * @param ban  (optional)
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
    public ApiResponse<Object> smsCancelWithHttpInfo(@javax.annotation.Nullable String orderid, @javax.annotation.Nullable String orderids, @javax.annotation.Nullable Integer expiry, @javax.annotation.Nullable Integer ban) throws ApiException {
        okhttp3.Call localVarCall = smsCancelValidateBeforeCall(orderid, orderids, expiry, ban, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Cancel SMS (asynchronously)
     * Cancels an order. An order that has not received a code is cancelled and refunded. An order that already has its code cannot be refunded; it is only archived (removed from your active orders).  Both answer &#x60;success: 1&#x60;; &#x60;action&#x60; tells them apart: &#x60;refunded&#x60; or &#x60;archived&#x60;.  Send &#x60;orderids&#x60; (comma-separated, at most 100) to cancel several orders at once; the response then lists one result per order under &#x60;results&#x60;.
     * @param orderid  (optional)
     * @param orderids  (optional)
     * @param expiry  (optional)
     * @param ban  (optional)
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
    public okhttp3.Call smsCancelAsync(@javax.annotation.Nullable String orderid, @javax.annotation.Nullable String orderids, @javax.annotation.Nullable Integer expiry, @javax.annotation.Nullable Integer ban, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = smsCancelValidateBeforeCall(orderid, orderids, expiry, ban, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for smsCancelAll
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
    public okhttp3.Call smsCancelAllCall(final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/sms/cancel_all";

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
    private okhttp3.Call smsCancelAllValidateBeforeCall(final ApiCallback _callback) throws ApiException {
        return smsCancelAllCall(_callback);

    }

    /**
     * Cancel All SMS
     * # Cancel your SMS order  ## Responses  | **Success** | {\&quot;success\&quot;:1} | | **Fail** | {\&quot;success\&quot;:0} |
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
    public Object smsCancelAll() throws ApiException {
        ApiResponse<Object> localVarResp = smsCancelAllWithHttpInfo();
        return localVarResp.getData();
    }

    /**
     * Cancel All SMS
     * # Cancel your SMS order  ## Responses  | **Success** | {\&quot;success\&quot;:1} | | **Fail** | {\&quot;success\&quot;:0} |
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
    public ApiResponse<Object> smsCancelAllWithHttpInfo() throws ApiException {
        okhttp3.Call localVarCall = smsCancelAllValidateBeforeCall(null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Cancel All SMS (asynchronously)
     * # Cancel your SMS order  ## Responses  | **Success** | {\&quot;success\&quot;:1} | | **Fail** | {\&quot;success\&quot;:0} |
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
    public okhttp3.Call smsCancelAllAsync(final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = smsCancelAllValidateBeforeCall(_callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for smsCheck
     * @param orderid  (required)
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
    public okhttp3.Call smsCheckCall(@javax.annotation.Nonnull String orderid, final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/sms/check";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        if (orderid != null) {
            localVarFormParams.put("orderid", orderid);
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
    private okhttp3.Call smsCheckValidateBeforeCall(@javax.annotation.Nonnull String orderid, final ApiCallback _callback) throws ApiException {
        // verify the required parameter 'orderid' is set
        if (orderid == null) {
            throw new ApiException("Missing the required parameter 'orderid' when calling smsCheck(Async)");
        }

        return smsCheckCall(orderid, _callback);

    }

    /**
     * Check SMS
     * You may run into ratelimits while using this endpoint for high rate requests, we recommend using /request/active instead as it will list all your orders at the same time.
     * @param orderid  (required)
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
    public Object smsCheck(@javax.annotation.Nonnull String orderid) throws ApiException {
        ApiResponse<Object> localVarResp = smsCheckWithHttpInfo(orderid);
        return localVarResp.getData();
    }

    /**
     * Check SMS
     * You may run into ratelimits while using this endpoint for high rate requests, we recommend using /request/active instead as it will list all your orders at the same time.
     * @param orderid  (required)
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
    public ApiResponse<Object> smsCheckWithHttpInfo(@javax.annotation.Nonnull String orderid) throws ApiException {
        okhttp3.Call localVarCall = smsCheckValidateBeforeCall(orderid, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Check SMS (asynchronously)
     * You may run into ratelimits while using this endpoint for high rate requests, we recommend using /request/active instead as it will list all your orders at the same time.
     * @param orderid  (required)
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
    public okhttp3.Call smsCheckAsync(@javax.annotation.Nonnull String orderid, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = smsCheckValidateBeforeCall(orderid, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for smsCheckResend
     * @param orderid  (required)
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
    public okhttp3.Call smsCheckResendCall(@javax.annotation.Nonnull String orderid, final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/sms/check_resend";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        if (orderid != null) {
            localVarFormParams.put("orderid", orderid);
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
    private okhttp3.Call smsCheckResendValidateBeforeCall(@javax.annotation.Nonnull String orderid, final ApiCallback _callback) throws ApiException {
        // verify the required parameter 'orderid' is set
        if (orderid == null) {
            throw new ApiException("Missing the required parameter 'orderid' when calling smsCheckResend(Async)");
        }

        return smsCheckResendCall(orderid, _callback);

    }

    /**
     * Check Resend
     * Check if the order can be resent or not.
     * @param orderid  (required)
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
    public Object smsCheckResend(@javax.annotation.Nonnull String orderid) throws ApiException {
        ApiResponse<Object> localVarResp = smsCheckResendWithHttpInfo(orderid);
        return localVarResp.getData();
    }

    /**
     * Check Resend
     * Check if the order can be resent or not.
     * @param orderid  (required)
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
    public ApiResponse<Object> smsCheckResendWithHttpInfo(@javax.annotation.Nonnull String orderid) throws ApiException {
        okhttp3.Call localVarCall = smsCheckResendValidateBeforeCall(orderid, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Check Resend (asynchronously)
     * Check if the order can be resent or not.
     * @param orderid  (required)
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
    public okhttp3.Call smsCheckResendAsync(@javax.annotation.Nonnull String orderid, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = smsCheckResendValidateBeforeCall(orderid, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for smsClearCache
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
    public okhttp3.Call smsClearCacheCall(final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/sms/clear_cache";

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
    private okhttp3.Call smsClearCacheValidateBeforeCall(final ApiCallback _callback) throws ApiException {
        return smsClearCacheCall(_callback);

    }

    /**
     * Clear SMS Cache
     * # Clear your previous SMS cache to allocate previous numbers again  ## Responses  | **Success** | {\&quot;success\&quot;:1} |   | **Fail** | {\&quot;success\&quot;:0} |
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
    public Object smsClearCache() throws ApiException {
        ApiResponse<Object> localVarResp = smsClearCacheWithHttpInfo();
        return localVarResp.getData();
    }

    /**
     * Clear SMS Cache
     * # Clear your previous SMS cache to allocate previous numbers again  ## Responses  | **Success** | {\&quot;success\&quot;:1} |   | **Fail** | {\&quot;success\&quot;:0} |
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
    public ApiResponse<Object> smsClearCacheWithHttpInfo() throws ApiException {
        okhttp3.Call localVarCall = smsClearCacheValidateBeforeCall(null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Clear SMS Cache (asynchronously)
     * # Clear your previous SMS cache to allocate previous numbers again  ## Responses  | **Success** | {\&quot;success\&quot;:1} |   | **Fail** | {\&quot;success\&quot;:0} |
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
    public okhttp3.Call smsClearCacheAsync(final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = smsClearCacheValidateBeforeCall(_callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for smsMissed
     * @param phonenumber Only return messages for this number, including the country code. Leave it out for all your numbers. (optional)
     * @param limit Maximum number of messages. Defaults to 100, at most 500. (optional)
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
    public okhttp3.Call smsMissedCall(@javax.annotation.Nullable Integer phonenumber, @javax.annotation.Nullable Integer limit, final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/sms/missed";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        if (phonenumber != null) {
            localVarFormParams.put("phonenumber", phonenumber);
        }

        if (limit != null) {
            localVarFormParams.put("limit", limit);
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
    private okhttp3.Call smsMissedValidateBeforeCall(@javax.annotation.Nullable Integer phonenumber, @javax.annotation.Nullable Integer limit, final ApiCallback _callback) throws ApiException {
        return smsMissedCall(phonenumber, limit, _callback);

    }

    /**
     * Missed SMS
     * Some messages arrive on a number from your one-time orders but cannot finish the order, such as Ticketmaster and Seated codes, Hark reward payouts or Neon Money Talks messages. This returns those messages, the same ones the Missed SMS tool on the website shows. Only numbers from pool Foxtrot are covered.  The newest messages come first. &#x60;url&#x60;, &#x60;code&#x60; and &#x60;email&#x60; hold the first link, code and email address found in the message, or an empty string.
     * @param phonenumber Only return messages for this number, including the country code. Leave it out for all your numbers. (optional)
     * @param limit Maximum number of messages. Defaults to 100, at most 500. (optional)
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
    public Object smsMissed(@javax.annotation.Nullable Integer phonenumber, @javax.annotation.Nullable Integer limit) throws ApiException {
        ApiResponse<Object> localVarResp = smsMissedWithHttpInfo(phonenumber, limit);
        return localVarResp.getData();
    }

    /**
     * Missed SMS
     * Some messages arrive on a number from your one-time orders but cannot finish the order, such as Ticketmaster and Seated codes, Hark reward payouts or Neon Money Talks messages. This returns those messages, the same ones the Missed SMS tool on the website shows. Only numbers from pool Foxtrot are covered.  The newest messages come first. &#x60;url&#x60;, &#x60;code&#x60; and &#x60;email&#x60; hold the first link, code and email address found in the message, or an empty string.
     * @param phonenumber Only return messages for this number, including the country code. Leave it out for all your numbers. (optional)
     * @param limit Maximum number of messages. Defaults to 100, at most 500. (optional)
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
    public ApiResponse<Object> smsMissedWithHttpInfo(@javax.annotation.Nullable Integer phonenumber, @javax.annotation.Nullable Integer limit) throws ApiException {
        okhttp3.Call localVarCall = smsMissedValidateBeforeCall(phonenumber, limit, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Missed SMS (asynchronously)
     * Some messages arrive on a number from your one-time orders but cannot finish the order, such as Ticketmaster and Seated codes, Hark reward payouts or Neon Money Talks messages. This returns those messages, the same ones the Missed SMS tool on the website shows. Only numbers from pool Foxtrot are covered.  The newest messages come first. &#x60;url&#x60;, &#x60;code&#x60; and &#x60;email&#x60; hold the first link, code and email address found in the message, or an empty string.
     * @param phonenumber Only return messages for this number, including the country code. Leave it out for all your numbers. (optional)
     * @param limit Maximum number of messages. Defaults to 100, at most 500. (optional)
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
    public okhttp3.Call smsMissedAsync(@javax.annotation.Nullable Integer phonenumber, @javax.annotation.Nullable Integer limit, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = smsMissedValidateBeforeCall(phonenumber, limit, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for smsReactivate
     * @param orderid  (required)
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
    public okhttp3.Call smsReactivateCall(@javax.annotation.Nonnull String orderid, final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/sms/reactivate";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        if (orderid != null) {
            localVarFormParams.put("orderid", orderid);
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
    private okhttp3.Call smsReactivateValidateBeforeCall(@javax.annotation.Nonnull String orderid, final ApiCallback _callback) throws ApiException {
        // verify the required parameter 'orderid' is set
        if (orderid == null) {
            throw new ApiException("Missing the required parameter 'orderid' when calling smsReactivate(Async)");
        }

        return smsReactivateCall(orderid, _callback);

    }

    /**
     * Reactivate SMS
     * This endpoint will reactivate an order, please keep in mind that these orders are NOT eligible for a refund after activating them.
     * @param orderid  (required)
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
    public Object smsReactivate(@javax.annotation.Nonnull String orderid) throws ApiException {
        ApiResponse<Object> localVarResp = smsReactivateWithHttpInfo(orderid);
        return localVarResp.getData();
    }

    /**
     * Reactivate SMS
     * This endpoint will reactivate an order, please keep in mind that these orders are NOT eligible for a refund after activating them.
     * @param orderid  (required)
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
    public ApiResponse<Object> smsReactivateWithHttpInfo(@javax.annotation.Nonnull String orderid) throws ApiException {
        okhttp3.Call localVarCall = smsReactivateValidateBeforeCall(orderid, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Reactivate SMS (asynchronously)
     * This endpoint will reactivate an order, please keep in mind that these orders are NOT eligible for a refund after activating them.
     * @param orderid  (required)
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
    public okhttp3.Call smsReactivateAsync(@javax.annotation.Nonnull String orderid, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = smsReactivateValidateBeforeCall(orderid, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for smsResend
     * @param orderid  (required)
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
    public okhttp3.Call smsResendCall(@javax.annotation.Nonnull String orderid, final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/sms/resend";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        if (orderid != null) {
            localVarFormParams.put("orderid", orderid);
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
    private okhttp3.Call smsResendValidateBeforeCall(@javax.annotation.Nonnull String orderid, final ApiCallback _callback) throws ApiException {
        // verify the required parameter 'orderid' is set
        if (orderid == null) {
            throw new ApiException("Missing the required parameter 'orderid' when calling smsResend(Async)");
        }

        return smsResendCall(orderid, _callback);

    }

    /**
     * Resend
     * # Resend  Resend the order. Keep in mind that some pools will have a charge per resend. You can see whether the resend will have a charge using the \&quot;Check Resend\&quot; endpoint  ## Responses  | **Success** | {\&quot;success\&quot;:1,\&quot;message\&quot;:\&quot;Number has been requested again\&quot;,\&quot;resend\&quot;:0} |   | **Fail** | {\&quot;success\&quot;:0,\&quot;message\&quot;:\&quot;Phonenumber could not be requested again, try later again.\&quot;,\&quot;resend\&quot;:0} |
     * @param orderid  (required)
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
    public Object smsResend(@javax.annotation.Nonnull String orderid) throws ApiException {
        ApiResponse<Object> localVarResp = smsResendWithHttpInfo(orderid);
        return localVarResp.getData();
    }

    /**
     * Resend
     * # Resend  Resend the order. Keep in mind that some pools will have a charge per resend. You can see whether the resend will have a charge using the \&quot;Check Resend\&quot; endpoint  ## Responses  | **Success** | {\&quot;success\&quot;:1,\&quot;message\&quot;:\&quot;Number has been requested again\&quot;,\&quot;resend\&quot;:0} |   | **Fail** | {\&quot;success\&quot;:0,\&quot;message\&quot;:\&quot;Phonenumber could not be requested again, try later again.\&quot;,\&quot;resend\&quot;:0} |
     * @param orderid  (required)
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
    public ApiResponse<Object> smsResendWithHttpInfo(@javax.annotation.Nonnull String orderid) throws ApiException {
        okhttp3.Call localVarCall = smsResendValidateBeforeCall(orderid, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Resend (asynchronously)
     * # Resend  Resend the order. Keep in mind that some pools will have a charge per resend. You can see whether the resend will have a charge using the \&quot;Check Resend\&quot; endpoint  ## Responses  | **Success** | {\&quot;success\&quot;:1,\&quot;message\&quot;:\&quot;Number has been requested again\&quot;,\&quot;resend\&quot;:0} |   | **Fail** | {\&quot;success\&quot;:0,\&quot;message\&quot;:\&quot;Phonenumber could not be requested again, try later again.\&quot;,\&quot;resend\&quot;:0} |
     * @param orderid  (required)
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
    public okhttp3.Call smsResendAsync(@javax.annotation.Nonnull String orderid, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = smsResendValidateBeforeCall(orderid, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for smsStock
     * @param country Country retrieved from &#39;&#39;Country list\\\&quot; endpoint (required)
     * @param service Service retrieved from &#39;&#39;Service list\\\&quot; endpoint (required)
     * @param pool Pool retrieved from &#39;&#39;Pool list\\\&quot; endpoint (optional)
     * @param includePrice  (optional)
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
    public okhttp3.Call smsStockCall(@javax.annotation.Nonnull String country, @javax.annotation.Nonnull String service, @javax.annotation.Nullable String pool, @javax.annotation.Nullable Integer includePrice, final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/sms/stock";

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

        if (includePrice != null) {
            localVarFormParams.put("include_price", includePrice);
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
    private okhttp3.Call smsStockValidateBeforeCall(@javax.annotation.Nonnull String country, @javax.annotation.Nonnull String service, @javax.annotation.Nullable String pool, @javax.annotation.Nullable Integer includePrice, final ApiCallback _callback) throws ApiException {
        // verify the required parameter 'country' is set
        if (country == null) {
            throw new ApiException("Missing the required parameter 'country' when calling smsStock(Async)");
        }

        // verify the required parameter 'service' is set
        if (service == null) {
            throw new ApiException("Missing the required parameter 'service' when calling smsStock(Async)");
        }

        return smsStockCall(country, service, pool, includePrice, _callback);

    }

    /**
     * One-time SMS stock
     * Retrieves the one-time SMS stock for a country and service, optionally for one pool.  ### Request Parameters  The API key is optional. Without it the request is limited to 20 calls a minute per IP address; with it the limit is 200 a minute.  ### Response  - &#x60;success&#x60; (integer): 1 when the stock could be read, 0 otherwise. - &#x60;amount&#x60; (integer): the numbers in stock.
     * @param country Country retrieved from &#39;&#39;Country list\\\&quot; endpoint (required)
     * @param service Service retrieved from &#39;&#39;Service list\\\&quot; endpoint (required)
     * @param pool Pool retrieved from &#39;&#39;Pool list\\\&quot; endpoint (optional)
     * @param includePrice  (optional)
     * @return Object
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
     </table>
     */
    public Object smsStock(@javax.annotation.Nonnull String country, @javax.annotation.Nonnull String service, @javax.annotation.Nullable String pool, @javax.annotation.Nullable Integer includePrice) throws ApiException {
        ApiResponse<Object> localVarResp = smsStockWithHttpInfo(country, service, pool, includePrice);
        return localVarResp.getData();
    }

    /**
     * One-time SMS stock
     * Retrieves the one-time SMS stock for a country and service, optionally for one pool.  ### Request Parameters  The API key is optional. Without it the request is limited to 20 calls a minute per IP address; with it the limit is 200 a minute.  ### Response  - &#x60;success&#x60; (integer): 1 when the stock could be read, 0 otherwise. - &#x60;amount&#x60; (integer): the numbers in stock.
     * @param country Country retrieved from &#39;&#39;Country list\\\&quot; endpoint (required)
     * @param service Service retrieved from &#39;&#39;Service list\\\&quot; endpoint (required)
     * @param pool Pool retrieved from &#39;&#39;Pool list\\\&quot; endpoint (optional)
     * @param includePrice  (optional)
     * @return ApiResponse&lt;Object&gt;
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
     </table>
     */
    public ApiResponse<Object> smsStockWithHttpInfo(@javax.annotation.Nonnull String country, @javax.annotation.Nonnull String service, @javax.annotation.Nullable String pool, @javax.annotation.Nullable Integer includePrice) throws ApiException {
        okhttp3.Call localVarCall = smsStockValidateBeforeCall(country, service, pool, includePrice, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * One-time SMS stock (asynchronously)
     * Retrieves the one-time SMS stock for a country and service, optionally for one pool.  ### Request Parameters  The API key is optional. Without it the request is limited to 20 calls a minute per IP address; with it the limit is 200 a minute.  ### Response  - &#x60;success&#x60; (integer): 1 when the stock could be read, 0 otherwise. - &#x60;amount&#x60; (integer): the numbers in stock.
     * @param country Country retrieved from &#39;&#39;Country list\\\&quot; endpoint (required)
     * @param service Service retrieved from &#39;&#39;Service list\\\&quot; endpoint (required)
     * @param pool Pool retrieved from &#39;&#39;Pool list\\\&quot; endpoint (optional)
     * @param includePrice  (optional)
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
    public okhttp3.Call smsStockAsync(@javax.annotation.Nonnull String country, @javax.annotation.Nonnull String service, @javax.annotation.Nullable String pool, @javax.annotation.Nullable Integer includePrice, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = smsStockValidateBeforeCall(country, service, pool, includePrice, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for smsUnarchive
     * @param orderid The order ID retrieved from /purchase/sms (required)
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
    public okhttp3.Call smsUnarchiveCall(@javax.annotation.Nonnull String orderid, final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/sms/unarchive";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        if (orderid != null) {
            localVarFormParams.put("orderid", orderid);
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
    private okhttp3.Call smsUnarchiveValidateBeforeCall(@javax.annotation.Nonnull String orderid, final ApiCallback _callback) throws ApiException {
        // verify the required parameter 'orderid' is set
        if (orderid == null) {
            throw new ApiException("Missing the required parameter 'orderid' when calling smsUnarchive(Async)");
        }

        return smsUnarchiveCall(orderid, _callback);

    }

    /**
     * Unarchive order
     * Move an archived order back to your active orders, so it shows up in **Active orders** and on your dashboard again. Use **Archive all orders** to archive them.
     * @param orderid The order ID retrieved from /purchase/sms (required)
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
    public Object smsUnarchive(@javax.annotation.Nonnull String orderid) throws ApiException {
        ApiResponse<Object> localVarResp = smsUnarchiveWithHttpInfo(orderid);
        return localVarResp.getData();
    }

    /**
     * Unarchive order
     * Move an archived order back to your active orders, so it shows up in **Active orders** and on your dashboard again. Use **Archive all orders** to archive them.
     * @param orderid The order ID retrieved from /purchase/sms (required)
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
    public ApiResponse<Object> smsUnarchiveWithHttpInfo(@javax.annotation.Nonnull String orderid) throws ApiException {
        okhttp3.Call localVarCall = smsUnarchiveValidateBeforeCall(orderid, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Unarchive order (asynchronously)
     * Move an archived order back to your active orders, so it shows up in **Active orders** and on your dashboard again. Use **Archive all orders** to archive them.
     * @param orderid The order ID retrieved from /purchase/sms (required)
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
    public okhttp3.Call smsUnarchiveAsync(@javax.annotation.Nonnull String orderid, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = smsUnarchiveValidateBeforeCall(orderid, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
}
