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

public class DepositsApi {
    private ApiClient localVarApiClient;
    private int localHostIndex;
    private String localCustomBaseUrl;

    public DepositsApi() {
        this(Configuration.getDefaultApiClient());
    }

    public DepositsApi(ApiClient apiClient) {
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
     * Build call for requestAddress
     * @param method The deposit method: a &#x60;name&#x60; from &#x60;/request/payment_methods&#x60;, such as &#x60;BTC&#x60; or &#x60;USDT.TRON&#x60; (required)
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
     </table>
     */
    public okhttp3.Call requestAddressCall(@javax.annotation.Nonnull String method, final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/request/address";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        if (method != null) {
            localVarFormParams.put("method", method);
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
    private okhttp3.Call requestAddressValidateBeforeCall(@javax.annotation.Nonnull String method, final ApiCallback _callback) throws ApiException {
        // verify the required parameter 'method' is set
        if (method == null) {
            throw new ApiException("Missing the required parameter 'method' when calling requestAddress(Async)");
        }

        return requestAddressCall(method, _callback);

    }

    /**
     * Deposit address
     * Returns your deposit address for a cryptocurrency, and creates it on the first call. What you send to the address is added to your balance once the payment confirms, less the method&#39;s fee.  You have one address per method. Later calls return the same address, so you can store it and reuse it for every deposit. An address can be replaced, for example by you on the [deposit page](https://www.smspool.net/balance/deposit); the address it replaced still credits your balance.  Send only the method&#39;s coin, on the method&#39;s network. Any other coin or network sent to the address is permanently lost.  An extra API key needs Full access for this endpoint. A Read only or Orders key is refused with &#x60;API_KEY_SCOPE&#x60;.  ### Response  - &#x60;success&#x60;: &#x60;1&#x60; when an address is returned. - &#x60;address&#x60;: the address to send to. - &#x60;minimum_deposit&#x60;: the smallest deposit in USD; &#x60;0&#x60; means there is none. A smaller payment is not credited. - &#x60;minimum_coin&#x60;, &#x60;minimum_ticker&#x60; and &#x60;minimum_label&#x60;: on some methods only. The minimum in the coin (&#x60;null&#x60; while the exchange rate is unknown), the coin&#39;s ticker, and the minimum as text. On these methods a smaller payment waits at the payment processor until you send the rest. - &#x60;fee_percent&#x60; and &#x60;fee_fixed&#x60;: the fee taken from each deposit, as a percentage of the amount plus a fixed amount in USD. - &#x60;fee_label&#x60;: the fee as text; empty when there is no fee. - &#x60;fee_live&#x60;: &#x60;true&#x60; when &#x60;fee_fixed&#x60; is an estimate of the network&#39;s current cost. The fee is then worked out again when your payment is credited and can be a little higher or lower.  ### When there is no address  These all answer with HTTP 200, so check for &#x60;address&#x60;:  - A method that is paid through a hosted checkout page has no address. The response has no &#x60;success&#x60; or &#x60;address&#x60;; it has a field named &#x60;create_..._form&#x60; set to &#x60;1&#x60;, and the fee fields. Deposit with such a method on the website. - &#x60;success: 0&#x60; with &#x60;Invalid payment method&#x60;: &#x60;method&#x60; is not the name of an active deposit method. - &#x60;success: 0&#x60; with &#x60;Failed to generate your address, please try again later!&#x60;: the payment processor did not issue an address. Try again later, or use another method.
     * @param method The deposit method: a &#x60;name&#x60; from &#x60;/request/payment_methods&#x60;, such as &#x60;BTC&#x60; or &#x60;USDT.TRON&#x60; (required)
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
     </table>
     */
    public Object requestAddress(@javax.annotation.Nonnull String method) throws ApiException {
        ApiResponse<Object> localVarResp = requestAddressWithHttpInfo(method);
        return localVarResp.getData();
    }

    /**
     * Deposit address
     * Returns your deposit address for a cryptocurrency, and creates it on the first call. What you send to the address is added to your balance once the payment confirms, less the method&#39;s fee.  You have one address per method. Later calls return the same address, so you can store it and reuse it for every deposit. An address can be replaced, for example by you on the [deposit page](https://www.smspool.net/balance/deposit); the address it replaced still credits your balance.  Send only the method&#39;s coin, on the method&#39;s network. Any other coin or network sent to the address is permanently lost.  An extra API key needs Full access for this endpoint. A Read only or Orders key is refused with &#x60;API_KEY_SCOPE&#x60;.  ### Response  - &#x60;success&#x60;: &#x60;1&#x60; when an address is returned. - &#x60;address&#x60;: the address to send to. - &#x60;minimum_deposit&#x60;: the smallest deposit in USD; &#x60;0&#x60; means there is none. A smaller payment is not credited. - &#x60;minimum_coin&#x60;, &#x60;minimum_ticker&#x60; and &#x60;minimum_label&#x60;: on some methods only. The minimum in the coin (&#x60;null&#x60; while the exchange rate is unknown), the coin&#39;s ticker, and the minimum as text. On these methods a smaller payment waits at the payment processor until you send the rest. - &#x60;fee_percent&#x60; and &#x60;fee_fixed&#x60;: the fee taken from each deposit, as a percentage of the amount plus a fixed amount in USD. - &#x60;fee_label&#x60;: the fee as text; empty when there is no fee. - &#x60;fee_live&#x60;: &#x60;true&#x60; when &#x60;fee_fixed&#x60; is an estimate of the network&#39;s current cost. The fee is then worked out again when your payment is credited and can be a little higher or lower.  ### When there is no address  These all answer with HTTP 200, so check for &#x60;address&#x60;:  - A method that is paid through a hosted checkout page has no address. The response has no &#x60;success&#x60; or &#x60;address&#x60;; it has a field named &#x60;create_..._form&#x60; set to &#x60;1&#x60;, and the fee fields. Deposit with such a method on the website. - &#x60;success: 0&#x60; with &#x60;Invalid payment method&#x60;: &#x60;method&#x60; is not the name of an active deposit method. - &#x60;success: 0&#x60; with &#x60;Failed to generate your address, please try again later!&#x60;: the payment processor did not issue an address. Try again later, or use another method.
     * @param method The deposit method: a &#x60;name&#x60; from &#x60;/request/payment_methods&#x60;, such as &#x60;BTC&#x60; or &#x60;USDT.TRON&#x60; (required)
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
     </table>
     */
    public ApiResponse<Object> requestAddressWithHttpInfo(@javax.annotation.Nonnull String method) throws ApiException {
        okhttp3.Call localVarCall = requestAddressValidateBeforeCall(method, null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Deposit address (asynchronously)
     * Returns your deposit address for a cryptocurrency, and creates it on the first call. What you send to the address is added to your balance once the payment confirms, less the method&#39;s fee.  You have one address per method. Later calls return the same address, so you can store it and reuse it for every deposit. An address can be replaced, for example by you on the [deposit page](https://www.smspool.net/balance/deposit); the address it replaced still credits your balance.  Send only the method&#39;s coin, on the method&#39;s network. Any other coin or network sent to the address is permanently lost.  An extra API key needs Full access for this endpoint. A Read only or Orders key is refused with &#x60;API_KEY_SCOPE&#x60;.  ### Response  - &#x60;success&#x60;: &#x60;1&#x60; when an address is returned. - &#x60;address&#x60;: the address to send to. - &#x60;minimum_deposit&#x60;: the smallest deposit in USD; &#x60;0&#x60; means there is none. A smaller payment is not credited. - &#x60;minimum_coin&#x60;, &#x60;minimum_ticker&#x60; and &#x60;minimum_label&#x60;: on some methods only. The minimum in the coin (&#x60;null&#x60; while the exchange rate is unknown), the coin&#39;s ticker, and the minimum as text. On these methods a smaller payment waits at the payment processor until you send the rest. - &#x60;fee_percent&#x60; and &#x60;fee_fixed&#x60;: the fee taken from each deposit, as a percentage of the amount plus a fixed amount in USD. - &#x60;fee_label&#x60;: the fee as text; empty when there is no fee. - &#x60;fee_live&#x60;: &#x60;true&#x60; when &#x60;fee_fixed&#x60; is an estimate of the network&#39;s current cost. The fee is then worked out again when your payment is credited and can be a little higher or lower.  ### When there is no address  These all answer with HTTP 200, so check for &#x60;address&#x60;:  - A method that is paid through a hosted checkout page has no address. The response has no &#x60;success&#x60; or &#x60;address&#x60;; it has a field named &#x60;create_..._form&#x60; set to &#x60;1&#x60;, and the fee fields. Deposit with such a method on the website. - &#x60;success: 0&#x60; with &#x60;Invalid payment method&#x60;: &#x60;method&#x60; is not the name of an active deposit method. - &#x60;success: 0&#x60; with &#x60;Failed to generate your address, please try again later!&#x60;: the payment processor did not issue an address. Try again later, or use another method.
     * @param method The deposit method: a &#x60;name&#x60; from &#x60;/request/payment_methods&#x60;, such as &#x60;BTC&#x60; or &#x60;USDT.TRON&#x60; (required)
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
     </table>
     */
    public okhttp3.Call requestAddressAsync(@javax.annotation.Nonnull String method, final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = requestAddressValidateBeforeCall(method, _callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
     * Build call for requestPaymentMethods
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
    public okhttp3.Call requestPaymentMethodsCall(final ApiCallback _callback) throws ApiException {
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
        String localVarPath = "/request/payment_methods";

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

        String[] localVarAuthNames = new String[] {  };
        return localVarApiClient.buildCall(basePath, localVarPath, "GET", localVarQueryParams, localVarCollectionQueryParams, localVarPostBody, localVarHeaderParams, localVarCookieParams, localVarFormParams, localVarAuthNames, _callback);
    }

    @SuppressWarnings("rawtypes")
    private okhttp3.Call requestPaymentMethodsValidateBeforeCall(final ApiCallback _callback) throws ApiException {
        return requestPaymentMethodsCall(_callback);

    }

    /**
     * Deposit methods
     * Lists the cryptocurrencies you can deposit with, one entry per coin and network. It needs no API key.  Pass an entry&#39;s &#x60;name&#x60; as &#x60;method&#x60; to &#x60;/request/address&#x60; to get your deposit address for it.  ### Response  A JSON array. Each entry has:  - &#x60;name&#x60;: the method&#39;s identifier. A coin that runs on several networks has one entry per network, named &#x60;COIN.NETWORK&#x60; (&#x60;USDT.TRON&#x60;). - &#x60;display_name&#x60;: the name shown on the website. - &#x60;category_name&#x60;: the group the method is listed under. - &#x60;minimum_deposit&#x60;: the smallest deposit in USD; &#x60;0&#x60; means there is none. - &#x60;fee_percent&#x60; and &#x60;fee_fixed&#x60;: the fee taken from a deposit, as a percentage of the amount plus a fixed amount in USD.  The other fields are for internal use and can change without notice.  For some methods the minimum and the fixed fee follow the network&#39;s current cost. &#x60;/request/address&#x60; returns the figures that apply at that moment, so use those when they differ from this list.
     * @return Object
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
     </table>
     */
    public Object requestPaymentMethods() throws ApiException {
        ApiResponse<Object> localVarResp = requestPaymentMethodsWithHttpInfo();
        return localVarResp.getData();
    }

    /**
     * Deposit methods
     * Lists the cryptocurrencies you can deposit with, one entry per coin and network. It needs no API key.  Pass an entry&#39;s &#x60;name&#x60; as &#x60;method&#x60; to &#x60;/request/address&#x60; to get your deposit address for it.  ### Response  A JSON array. Each entry has:  - &#x60;name&#x60;: the method&#39;s identifier. A coin that runs on several networks has one entry per network, named &#x60;COIN.NETWORK&#x60; (&#x60;USDT.TRON&#x60;). - &#x60;display_name&#x60;: the name shown on the website. - &#x60;category_name&#x60;: the group the method is listed under. - &#x60;minimum_deposit&#x60;: the smallest deposit in USD; &#x60;0&#x60; means there is none. - &#x60;fee_percent&#x60; and &#x60;fee_fixed&#x60;: the fee taken from a deposit, as a percentage of the amount plus a fixed amount in USD.  The other fields are for internal use and can change without notice.  For some methods the minimum and the fixed fee follow the network&#39;s current cost. &#x60;/request/address&#x60; returns the figures that apply at that moment, so use those when they differ from this list.
     * @return ApiResponse&lt;Object&gt;
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table border="1">
       <caption>Response Details</caption>
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> OK </td><td>  -  </td></tr>
     </table>
     */
    public ApiResponse<Object> requestPaymentMethodsWithHttpInfo() throws ApiException {
        okhttp3.Call localVarCall = requestPaymentMethodsValidateBeforeCall(null);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Deposit methods (asynchronously)
     * Lists the cryptocurrencies you can deposit with, one entry per coin and network. It needs no API key.  Pass an entry&#39;s &#x60;name&#x60; as &#x60;method&#x60; to &#x60;/request/address&#x60; to get your deposit address for it.  ### Response  A JSON array. Each entry has:  - &#x60;name&#x60;: the method&#39;s identifier. A coin that runs on several networks has one entry per network, named &#x60;COIN.NETWORK&#x60; (&#x60;USDT.TRON&#x60;). - &#x60;display_name&#x60;: the name shown on the website. - &#x60;category_name&#x60;: the group the method is listed under. - &#x60;minimum_deposit&#x60;: the smallest deposit in USD; &#x60;0&#x60; means there is none. - &#x60;fee_percent&#x60; and &#x60;fee_fixed&#x60;: the fee taken from a deposit, as a percentage of the amount plus a fixed amount in USD.  The other fields are for internal use and can change without notice.  For some methods the minimum and the fixed fee follow the network&#39;s current cost. &#x60;/request/address&#x60; returns the figures that apply at that moment, so use those when they differ from this list.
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
    public okhttp3.Call requestPaymentMethodsAsync(final ApiCallback<Object> _callback) throws ApiException {

        okhttp3.Call localVarCall = requestPaymentMethodsValidateBeforeCall(_callback);
        Type localVarReturnType = new TypeToken<Object>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
}
