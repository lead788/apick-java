package io.github.lead788.apick;

import java.util.Map;

/**
 * 에이픽 RESTful API 클라이언트(자동 생성). 요청 값은 REST 필드 이름 그대로 넘깁니다.
 * APICK RESTful API client (generated). Pass request values using the REST field names.
 */
public final class ApickClient {
    private final ApickHttp http;

    /** API 키로 만듭니다. / Create with an API key. */
    public ApickClient(String apiKey) {
        this(ApickOptions.builder().apiKey(apiKey).build());
    }

    public ApickClient(ApickOptions options) {
        this.http = new ApickHttp(options);
    }

    /** 환경변수 APICK_API_KEY 로 만듭니다. / Create from the APICK_API_KEY environment variable. */
    public static ApickClient fromEnv() {
        return new ApickClient(ApickOptions.builder().build());
    }

    /** 서비스 이름 목록과 호출 규격. / Service names and their call shapes. */
    public static Map<String, ApickServiceDef> services() {
        return ApickServices.ALL;
    }

    /** 서비스 이름으로 호출합니다. / Call a service by name. */
    public ApickResult call(String service, Map<String, ?> params) {
        return call(service, params, null);
    }

    /** 멱등 키를 지정해 호출합니다(같은 키의 재시도는 한 번만 처리). / Call with an idempotency key. */
    public ApickResult call(String service, Map<String, ?> params, String idempotencyKey) {
        ApickServiceDef def = ApickServices.ALL.get(service);
        if (def == null) throw new IllegalArgumentException("Unknown APICK service: " + service);
        return http.call(service, def, params, idempotencyKey);
    }

    /** POST /rest/biz_detail */
    public ApickResult businessDetails(Map<String, ?> params) {
        return call("businessDetails", params);
    }

    /** POST /rest/venture_biz_info */
    public ApickResult ventureBusiness(Map<String, ?> params) {
        return call("ventureBusiness", params);
    }

    /** POST /rest/ecommerce_registration */
    public ApickResult ecommerceRegistration(Map<String, ?> params) {
        return call("ecommerceRegistration", params);
    }

    /** POST /rest/parcel_tracking */
    public ApickResult trackParcel(Map<String, ?> params) {
        return call("trackParcel", params);
    }

    /** POST /rest/parcel_tracking_auto */
    public ApickResult trackParcelAuto(Map<String, ?> params) {
        return call("trackParcelAuto", params);
    }

    /** POST /rest/check_email_valid */
    public ApickResult validateEmail(Map<String, ?> params) {
        return call("validateEmail", params);
    }

    /** POST /rest/check_phone_valid */
    public ApickResult validatePhone(Map<String, ?> params) {
        return call("validatePhone", params);
    }

    /** POST /rest/holiday_info */
    public ApickResult holidays(Map<String, ?> params) {
        return call("holidays", params);
    }

    /** POST /rest/search_juso */
    public ApickResult searchAddress(Map<String, ?> params) {
        return call("searchAddress", params);
    }

    /** POST /rest/vehicle_model_info */
    public ApickResult vehicleModelInfo(Map<String, ?> params) {
        return call("vehicleModelInfo", params);
    }

    /** POST /rest/vehicle_catalog */
    public ApickResult vehicleCatalog(Map<String, ?> params) {
        return call("vehicleCatalog", params);
    }

    /** POST /rest/ocr */
    public ApickResult ocr(Map<String, ?> params) {
        return call("ocr", params);
    }

    /** POST /rest/business_doc_ocr */
    public ApickResult readBusinessDocument(Map<String, ?> params) {
        return call("readBusinessDocument", params);
    }

    /** POST /rest/face_similarity */
    public ApickResult faceSimilarity(Map<String, ?> params) {
        return call("faceSimilarity", params);
    }

    /** POST /rest/hide_rrn (binary) */
    public ApickResult maskResidentNumber(Map<String, ?> params) {
        return call("maskResidentNumber", params);
    }

    /** POST /rest/identity_document_residence_card */
    public ApickResult maskResidenceCard(Map<String, ?> params) {
        return call("maskResidenceCard", params);
    }

    /** POST /rest/identity_document_passport */
    public ApickResult maskPassport(Map<String, ?> params) {
        return call("maskPassport", params);
    }

    /** POST /rest/identity_document_id_card */
    public ApickResult maskIdCard(Map<String, ?> params) {
        return call("maskIdCard", params);
    }

    /** POST /rest/identity_document_driver_license */
    public ApickResult maskDriverLicense(Map<String, ?> params) {
        return call("maskDriverLicense", params);
    }

    /** POST /rest/nslookup */
    public ApickResult dnsLookup(Map<String, ?> params) {
        return call("dnsLookup", params);
    }

    /** POST /rest/location */
    public ApickResult geolocate(Map<String, ?> params) {
        return call("geolocate", params);
    }

    /** POST /rest/whois */
    public ApickResult whois(Map<String, ?> params) {
        return call("whois", params);
    }

    /** POST /rest/google_search */
    public ApickResult googleSearch(Map<String, ?> params) {
        return call("googleSearch", params);
    }

    /** POST /rest/google_image_search */
    public ApickResult googleImageSearch(Map<String, ?> params) {
        return call("googleImageSearch", params);
    }

    /** POST /rest/google_news_search */
    public ApickResult googleNewsSearch(Map<String, ?> params) {
        return call("googleNewsSearch", params);
    }

    /** POST /rest/google_shopping_search */
    public ApickResult googleShoppingSearch(Map<String, ?> params) {
        return call("googleShoppingSearch", params);
    }

    /** POST /rest/google_maps_search */
    public ApickResult googleMapsSearch(Map<String, ?> params) {
        return call("googleMapsSearch", params);
    }

    /** POST /rest/google_rank_check */
    public ApickResult googleRankCheck(Map<String, ?> params) {
        return call("googleRankCheck", params);
    }

    /** POST /rest/instagram_profile */
    public ApickResult instagramProfile(Map<String, ?> params) {
        return call("instagramProfile", params);
    }

    /** POST /rest/instagram_post */
    public ApickResult instagramPost(Map<String, ?> params) {
        return call("instagramPost", params);
    }

    /** POST /rest/tiktok_profile */
    public ApickResult tiktokProfile(Map<String, ?> params) {
        return call("tiktokProfile", params);
    }

    /** POST /rest/amazon_product */
    public ApickResult amazonProduct(Map<String, ?> params) {
        return call("amazonProduct", params);
    }

    /** POST /rest/x_profile */
    public ApickResult xProfile(Map<String, ?> params) {
        return call("xProfile", params);
    }

    /** POST /rest/x_post */
    public ApickResult xPost(Map<String, ?> params) {
        return call("xPost", params);
    }

    /** POST /rest/coupang_product */
    public ApickResult coupangProduct(Map<String, ?> params) {
        return call("coupangProduct", params);
    }

    /** POST /rest/naver_shopping_product */
    public ApickResult naverShoppingProduct(Map<String, ?> params) {
        return call("naverShoppingProduct", params);
    }

    /** POST /rest/linkedin_profile */
    public ApickResult linkedinProfile(Map<String, ?> params) {
        return call("linkedinProfile", params);
    }

    /** POST /rest/linkedin_company */
    public ApickResult linkedinCompany(Map<String, ?> params) {
        return call("linkedinCompany", params);
    }

    /** POST /rest/linkedin_job */
    public ApickResult linkedinJob(Map<String, ?> params) {
        return call("linkedinJob", params);
    }

    /** POST /rest/court_auction */
    public ApickResult courtAuction(Map<String, ?> params) {
        return call("courtAuction", params);
    }

    /** POST /rest/court_auction_search */
    public ApickResult courtAuctionSearch(Map<String, ?> params) {
        return call("courtAuctionSearch", params);
    }

    /** POST /rest/court_auction_changes */
    public ApickResult courtAuctionChanges(Map<String, ?> params) {
        return call("courtAuctionChanges", params);
    }

    /** POST /rest/court_auction_photos */
    public ApickResult courtAuctionPhotos(Map<String, ?> params) {
        return call("courtAuctionPhotos", params);
    }

    /** POST /rest/court_auction_docs */
    public ApickResult courtAuctionDocs(Map<String, ?> params) {
        return call("courtAuctionDocs", params);
    }

    /** POST /rest/court_auction_docs/status */
    public ApickResult courtAuctionDocsStatus(Map<String, ?> params) {
        return call("courtAuctionDocsStatus", params);
    }

    /** GET /rest/court_auction_jobs/{jobId} */
    public ApickResult courtAuctionJob(Map<String, ?> params) {
        return call("courtAuctionJob", params);
    }

    /** GET /rest/court_auction_jobs/{jobId}/file (binary) */
    public ApickResult courtAuctionJobFile(Map<String, ?> params) {
        return call("courtAuctionJobFile", params);
    }

    /** POST /rest/bid_notice */
    public ApickResult bidNotice(Map<String, ?> params) {
        return call("bidNotice", params);
    }

    /** POST /rest/bid_award */
    public ApickResult bidAward(Map<String, ?> params) {
        return call("bidAward", params);
    }

    /** POST /rest/dart_disclosure */
    public ApickResult dartDisclosure(Map<String, ?> params) {
        return call("dartDisclosure", params);
    }

    /** POST /rest/dart_company */
    public ApickResult dartCompany(Map<String, ?> params) {
        return call("dartCompany", params);
    }

    /** POST /rest/dart_financials */
    public ApickResult dartFinancials(Map<String, ?> params) {
        return call("dartFinancials", params);
    }

    /** POST /rest/rtms_trade */
    public ApickResult rtmsTrade(Map<String, ?> params) {
        return call("rtmsTrade", params);
    }

    /** POST /rest/rtms_rent */
    public ApickResult rtmsRent(Map<String, ?> params) {
        return call("rtmsRent", params);
    }

    /** POST /rest/registry_doc_verify */
    public ApickResult registryDocVerify(Map<String, ?> params) {
        return call("registryDocVerify", params);
    }

    /** POST /rest/corp_finance */
    public ApickResult corpFinance(Map<String, ?> params) {
        return call("corpFinance", params);
    }

    /** POST /rest/bldrgst */
    public ApickResult buildingRegister(Map<String, ?> params) {
        return call("buildingRegister", params);
    }

    /** POST /rest/app_reviews */
    public ApickResult appReviews(Map<String, ?> params) {
        return call("appReviews", params);
    }

    /** POST /rest/vehicle_emission */
    public ApickResult vehicleEmission(Map<String, ?> params) {
        return call("vehicleEmission", params);
    }

    /** POST /rest/exchange_rate */
    public ApickResult exchangeRate(Map<String, ?> params) {
        return call("exchangeRate", params);
    }

    /** POST /rest/vehicle_recall */
    public ApickResult vehicleRecall(Map<String, ?> params) {
        return call("vehicleRecall", params);
    }

    /** POST /rest/hipass_unpaid */
    public ApickResult hipassUnpaid(Map<String, ?> params) {
        return call("hipassUnpaid", params);
    }

    /** POST /rest/vehicle_tax_calc */
    public ApickResult vehicleTaxCalc(Map<String, ?> params) {
        return call("vehicleTaxCalc", params);
    }

    /** POST /rest/geo_standardize */
    public ApickResult geoStandardize(Map<String, ?> params) {
        return call("geoStandardize", params);
    }

    /** POST /rest/geo_batch_geocode */
    public ApickResult geoBatchGeocode(Map<String, ?> params) {
        return call("geoBatchGeocode", params);
    }

    /** POST /rest/geo_reverse */
    public ApickResult geoReverse(Map<String, ?> params) {
        return call("geoReverse", params);
    }

    /** POST /rest/geo_address_search */
    public ApickResult geoAddressSearch(Map<String, ?> params) {
        return call("geoAddressSearch", params);
    }

    /** POST /rest/geo_place_search */
    public ApickResult geoPlaceSearch(Map<String, ?> params) {
        return call("geoPlaceSearch", params);
    }

    /** POST /rest/geo_admin_code */
    public ApickResult geoAdminCode(Map<String, ?> params) {
        return call("geoAdminCode", params);
    }

    /** POST /rest/geo_compare_address */
    public ApickResult geoCompareAddress(Map<String, ?> params) {
        return call("geoCompareAddress", params);
    }

    /** POST /rest/geo_measure */
    public ApickResult geoMeasure(Map<String, ?> params) {
        return call("geoMeasure", params);
    }

    /** POST /rest/geo_geojson_analyze */
    public ApickResult geoGeojsonAnalyze(Map<String, ?> params) {
        return call("geoGeojsonAnalyze", params);
    }

    /** POST /rest/geo_address_quality */
    public ApickResult geoAddressQuality(Map<String, ?> params) {
        return call("geoAddressQuality", params);
    }

    /** POST /rest/geo_address_autocomplete */
    public ApickResult geoAddressAutocomplete(Map<String, ?> params) {
        return call("geoAddressAutocomplete", params);
    }

    /** POST /rest/geo_district_boundary */
    public ApickResult geoDistrictBoundary(Map<String, ?> params) {
        return call("geoDistrictBoundary", params);
    }

    /** POST /rest/geo_neighborhood */
    public ApickResult geoNeighborhood(Map<String, ?> params) {
        return call("geoNeighborhood", params);
    }

    /** POST /rest/registry_realestate_search */
    public ApickResult registryRealestateSearch(Map<String, ?> params) {
        return call("registryRealestateSearch", params);
    }

    /** POST /rest/registry_corporate_search */
    public ApickResult registryCorporateSearch(Map<String, ?> params) {
        return call("registryCorporateSearch", params);
    }

    /** POST /rest/registry_realestate_jobs (binary) */
    public ApickResult createRegistryRealestateJob(Map<String, ?> params) {
        return call("createRegistryRealestateJob", params);
    }

    /** POST /rest/registry_corporate_jobs (binary) */
    public ApickResult createRegistryCorporateJob(Map<String, ?> params) {
        return call("createRegistryCorporateJob", params);
    }

    /** POST /rest/url_screenshot (binary) */
    public ApickResult screenshot(Map<String, ?> params) {
        return call("screenshot", params);
    }

    /** POST /rest/youtube_metadata */
    public ApickResult youtubeMetadata(Map<String, ?> params) {
        return call("youtubeMetadata", params);
    }

    /** POST /rest/youtube_thumbnail (binary) */
    public ApickResult youtubeThumbnail(Map<String, ?> params) {
        return call("youtubeThumbnail", params);
    }

    /** POST /rest/youtube_subtitle_list */
    public ApickResult youtubeSubtitleList(Map<String, ?> params) {
        return call("youtubeSubtitleList", params);
    }

    /** POST /rest/youtube_subtitle (binary) */
    public ApickResult youtubeSubtitle(Map<String, ?> params) {
        return call("youtubeSubtitle", params);
    }

    /** POST /rest/youtube_search */
    public ApickResult youtubeSearch(Map<String, ?> params) {
        return call("youtubeSearch", params);
    }

    /** POST /rest/youtube_channel */
    public ApickResult youtubeChannel(Map<String, ?> params) {
        return call("youtubeChannel", params);
    }

    /** POST /rest/youtube_playlist */
    public ApickResult youtubePlaylist(Map<String, ?> params) {
        return call("youtubePlaylist", params);
    }

    /** POST /rest/youtube_hashtag */
    public ApickResult youtubeHashtag(Map<String, ?> params) {
        return call("youtubeHashtag", params);
    }

    /** POST /rest/youtube_comments */
    public ApickResult youtubeComments(Map<String, ?> params) {
        return call("youtubeComments", params);
    }

    /** POST /rest/tts/jobs */
    public ApickResult createTtsJob(Map<String, ?> params) {
        return call("createTtsJob", params);
    }

    /** POST /rest/seedance/jobs */
    public ApickResult createVideoJob(Map<String, ?> params) {
        return call("createVideoJob", params);
    }

    /** POST /rest/html_to_pdf (binary) */
    public ApickResult htmlToPdf(Map<String, ?> params) {
        return call("htmlToPdf", params);
    }

    /** POST /rest/document_create */
    public ApickResult documentCreate(Map<String, ?> params) {
        return call("documentCreate", params);
    }

    /** POST /rest/document_list */
    public ApickResult documentList(Map<String, ?> params) {
        return call("documentList", params);
    }

    /** POST /rest/document_get */
    public ApickResult documentGet(Map<String, ?> params) {
        return call("documentGet", params);
    }

    /** POST /rest/document_update */
    public ApickResult documentUpdate(Map<String, ?> params) {
        return call("documentUpdate", params);
    }

    /** POST /rest/document_delete */
    public ApickResult documentDelete(Map<String, ?> params) {
        return call("documentDelete", params);
    }

    /** POST /rest/document_ai_write */
    public ApickResult documentAiWrite(Map<String, ?> params) {
        return call("documentAiWrite", params);
    }

    /** POST /rest/document_quote */
    public ApickResult documentQuote(Map<String, ?> params) {
        return call("documentQuote", params);
    }

    /** POST /rest/document_download (binary) */
    public ApickResult documentDownload(Map<String, ?> params) {
        return call("documentDownload", params);
    }

    /** POST /rest/document_quota */
    public ApickResult documentQuota(Map<String, ?> params) {
        return call("documentQuota", params);
    }

    /** POST /rest/document_template */
    public ApickResult documentTemplate(Map<String, ?> params) {
        return call("documentTemplate", params);
    }

    /** POST /rest/document_templates */
    public ApickResult documentTemplates(Map<String, ?> params) {
        return call("documentTemplates", params);
    }

    /** POST /rest/document_assist */
    public ApickResult documentAssist(Map<String, ?> params) {
        return call("documentAssist", params);
    }

    /** POST /rest/document_review */
    public ApickResult documentReview(Map<String, ?> params) {
        return call("documentReview", params);
    }

    /** POST /rest/document_attachment_list */
    public ApickResult documentAttachmentList(Map<String, ?> params) {
        return call("documentAttachmentList", params);
    }

    /** POST /rest/document_attachment_add */
    public ApickResult documentAttachmentAdd(Map<String, ?> params) {
        return call("documentAttachmentAdd", params);
    }

    /** POST /rest/document_attachment_remove */
    public ApickResult documentAttachmentRemove(Map<String, ?> params) {
        return call("documentAttachmentRemove", params);
    }

    /** POST /rest/document_download_bundle (binary) */
    public ApickResult documentDownloadBundle(Map<String, ?> params) {
        return call("documentDownloadBundle", params);
    }

    /** POST /rest/document_download_pdf (binary) */
    public ApickResult documentDownloadPdf(Map<String, ?> params) {
        return call("documentDownloadPdf", params);
    }

    /** POST /rest/document_workflow_quote */
    public ApickResult documentWorkflowQuote(Map<String, ?> params) {
        return call("documentWorkflowQuote", params);
    }

    /** POST /rest/document_workflow_start */
    public ApickResult documentWorkflowStart(Map<String, ?> params) {
        return call("documentWorkflowStart", params);
    }

    /** POST /rest/document_workflow_get */
    public ApickResult documentWorkflowGet(Map<String, ?> params) {
        return call("documentWorkflowGet", params);
    }

    /** POST /rest/document_workflow_answer */
    public ApickResult documentWorkflowAnswer(Map<String, ?> params) {
        return call("documentWorkflowAnswer", params);
    }

    /** POST /rest/document_workflow_apply */
    public ApickResult documentWorkflowApply(Map<String, ?> params) {
        return call("documentWorkflowApply", params);
    }

    /** POST /rest/document_workflow_cancel */
    public ApickResult documentWorkflowCancel(Map<String, ?> params) {
        return call("documentWorkflowCancel", params);
    }

    /** POST /rest/document_verify */
    public ApickResult documentVerify(Map<String, ?> params) {
        return call("documentVerify", params);
    }

    /** POST /rest/document_finalize */
    public ApickResult documentFinalize(Map<String, ?> params) {
        return call("documentFinalize", params);
    }

    /** POST /rest/form_document (binary) */
    public ApickResult formDocument(Map<String, ?> params) {
        return call("formDocument", params);
    }

    /** POST /rest/form_document_batch (binary) */
    public ApickResult formBundle(Map<String, ?> params) {
        return call("formBundle", params);
    }

    /** POST /rest/form_list */
    public ApickResult formList(Map<String, ?> params) {
        return call("formList", params);
    }

    /** POST /rest/form_fields */
    public ApickResult formFields(Map<String, ?> params) {
        return call("formFields", params);
    }

    /** POST /rest/form_preview */
    public ApickResult formPreview(Map<String, ?> params) {
        return call("formPreview", params);
    }

    /** POST /rest/form_ai_fill */
    public ApickResult formAiFill(Map<String, ?> params) {
        return call("formAiFill", params);
    }

    /** POST /rest/json_to_excel (binary) */
    public ApickResult jsonToExcel(Map<String, ?> params) {
        return call("jsonToExcel", params);
    }

    /** POST /rest/llm/text_summary */
    public ApickResult summarize(Map<String, ?> params) {
        return call("summarize", params);
    }

    /** POST /rest/llm/text_polish */
    public ApickResult polish(Map<String, ?> params) {
        return call("polish", params);
    }

    /** POST /rest/image-generation/generate */
    public ApickResult generateImages(Map<String, ?> params) {
        return call("generateImages", params);
    }

    /** POST /rest/req_employment */
    public ApickResult requestEmployment(Map<String, ?> params) {
        return call("requestEmployment", params);
    }

    /** POST /rest/req_personal_income */
    public ApickResult requestPersonalIncome(Map<String, ?> params) {
        return call("requestPersonalIncome", params);
    }

    /** POST /rest/req_nps_join_history */
    public ApickResult requestNpsJoinHistory(Map<String, ?> params) {
        return call("requestNpsJoinHistory", params);
    }

    /** POST /rest/req_nps_deduction_cert */
    public ApickResult requestNpsDeductionCert(Map<String, ?> params) {
        return call("requestNpsDeductionCert", params);
    }

    /** POST /rest/req_nps_career_history */
    public ApickResult requestNpsCareerHistory(Map<String, ?> params) {
        return call("requestNpsCareerHistory", params);
    }

    /** POST /rest/req_nps_join_cert */
    public ApickResult requestNpsJoinCert(Map<String, ?> params) {
        return call("requestNpsJoinCert", params);
    }

    /** POST /rest/req_nps_career_cert */
    public ApickResult requestNpsCareerCert(Map<String, ?> params) {
        return call("requestNpsCareerCert", params);
    }

    /** POST /rest/req_nps_lump_sum_cert */
    public ApickResult requestNpsLumpSumCert(Map<String, ?> params) {
        return call("requestNpsLumpSumCert", params);
    }

    /** POST /rest/req_nps_rehabilitation_cert */
    public ApickResult requestNpsRehabilitationCert(Map<String, ?> params) {
        return call("requestNpsRehabilitationCert", params);
    }

    /** POST /rest/req_nps_pension_tax_cert */
    public ApickResult requestNpsPensionTaxCert(Map<String, ?> params) {
        return call("requestNpsPensionTaxCert", params);
    }

    /** POST /rest/req_nps_pension_payment_cert */
    public ApickResult requestNpsPensionPaymentCert(Map<String, ?> params) {
        return call("requestNpsPensionPaymentCert", params);
    }

    /** POST /rest/req_nps_member_cert */
    public ApickResult requestNpsMemberCert(Map<String, ?> params) {
        return call("requestNpsMemberCert", params);
    }

    /** POST /rest/req_nps_paid_cert */
    public ApickResult requestNpsPaidCert(Map<String, ?> params) {
        return call("requestNpsPaidCert", params);
    }

    /** POST /rest/req_nps_contribution_unpaid_cert */
    public ApickResult requestNpsContributionUnpaidCert(Map<String, ?> params) {
        return call("requestNpsContributionUnpaidCert", params);
    }

    /** POST /rest/req_driving_license */
    public ApickResult requestDrivingLicense(Map<String, ?> params) {
        return call("requestDrivingLicense", params);
    }

    /** POST /rest/req_health_checkup */
    public ApickResult requestHealthCheckup(Map<String, ?> params) {
        return call("requestHealthCheckup", params);
    }

    /** POST /rest/req_cash_receipt_deduction */
    public ApickResult requestCashReceiptDeduction(Map<String, ?> params) {
        return call("requestCashReceiptDeduction", params);
    }

    /** POST /rest/req_tax_return_history */
    public ApickResult requestTaxReturnHistory(Map<String, ?> params) {
        return call("requestTaxReturnHistory", params);
    }

    /** POST /rest/req_income_amount_cert */
    public ApickResult requestIncomeAmountCert(Map<String, ?> params) {
        return call("requestIncomeAmountCert", params);
    }

    /** POST /rest/req_pension_credit_cert */
    public ApickResult requestPensionCreditCert(Map<String, ?> params) {
        return call("requestPensionCreditCert", params);
    }

    /** POST /rest/req_fact_cert */
    public ApickResult requestFactCert(Map<String, ?> params) {
        return call("requestFactCert", params);
    }

    /** POST /rest/req_tax_clearance_cert */
    public ApickResult requestTaxClearanceCert(Map<String, ?> params) {
        return call("requestTaxClearanceCert", params);
    }

    /** POST /rest/req_income_cert_bundle */
    public ApickResult requestIncomeCertBundle(Map<String, ?> params) {
        return call("requestIncomeCertBundle", params);
    }

    /** POST /rest/req_business_cert_bundle */
    public ApickResult requestBusinessCertBundle(Map<String, ?> params) {
        return call("requestBusinessCertBundle", params);
    }

    /** POST /rest/req_business_registration_cert */
    public ApickResult requestBusinessRegistrationCert(Map<String, ?> params) {
        return call("requestBusinessRegistrationCert", params);
    }

    /** POST /rest/req_vat_tax_base_cert */
    public ApickResult requestVatTaxBaseCert(Map<String, ?> params) {
        return call("requestVatTaxBaseCert", params);
    }

    /** POST /rest/req_financial_statement_cert */
    public ApickResult requestFinancialStatementCert(Map<String, ?> params) {
        return call("requestFinancialStatementCert", params);
    }

    /** POST /rest/req_closure_cert */
    public ApickResult requestClosureCert(Map<String, ?> params) {
        return call("requestClosureCert", params);
    }

    /** POST /rest/req_resident_registration */
    public ApickResult requestResidentRegistration(Map<String, ?> params) {
        return call("requestResidentRegistration", params);
    }

    /** POST /rest/req_resident_registration_cho */
    public ApickResult requestResidentRegistrationCho(Map<String, ?> params) {
        return call("requestResidentRegistrationCho", params);
    }

    /** POST /rest/req_gov24_bundle */
    public ApickResult requestGov24Bundle(Map<String, ?> params) {
        return call("requestGov24Bundle", params);
    }

    /** POST /rest/req_vehicle_register_doc */
    public ApickResult requestVehicleRegisterDoc(Map<String, ?> params) {
        return call("requestVehicleRegisterDoc", params);
    }

    /** POST /rest/req_nps_bundle */
    public ApickResult requestNpsBundle(Map<String, ?> params) {
        return call("requestNpsBundle", params);
    }

    /** POST /rest/req_hometax_bundle */
    public ApickResult requestHometaxBundle(Map<String, ?> params) {
        return call("requestHometaxBundle", params);
    }

    /** POST /rest/req_hometax_biz_bundle */
    public ApickResult requestHometaxBizBundle(Map<String, ?> params) {
        return call("requestHometaxBizBundle", params);
    }

    /** POST /rest/req_efine_license_info */
    public ApickResult requestEfineLicenseInfo(Map<String, ?> params) {
        return call("requestEfineLicenseInfo", params);
    }

    /** POST /rest/req_efine_penalty_points */
    public ApickResult requestEfinePenaltyPoints(Map<String, ?> params) {
        return call("requestEfinePenaltyPoints", params);
    }

    /** POST /rest/req_efine_license_suspension */
    public ApickResult requestEfineLicenseSuspension(Map<String, ?> params) {
        return call("requestEfineLicenseSuspension", params);
    }

    /** POST /rest/req_efine_license_incapacity */
    public ApickResult requestEfineLicenseIncapacity(Map<String, ?> params) {
        return call("requestEfineLicenseIncapacity", params);
    }

    /** POST /rest/req_efine_international_license */
    public ApickResult requestEfineInternationalLicense(Map<String, ?> params) {
        return call("requestEfineInternationalLicense", params);
    }

    /** POST /rest/req_efine_muin_list */
    public ApickResult requestEfineMuinList(Map<String, ?> params) {
        return call("requestEfineMuinList", params);
    }

    /** POST /rest/req_efine_fine_unpaid */
    public ApickResult requestEfineFineUnpaid(Map<String, ?> params) {
        return call("requestEfineFineUnpaid", params);
    }

    /** POST /rest/req_efine_fine_paid */
    public ApickResult requestEfineFinePaid(Map<String, ?> params) {
        return call("requestEfineFinePaid", params);
    }

    /** POST /rest/req_efine_penalty_unpaid */
    public ApickResult requestEfinePenaltyUnpaid(Map<String, ?> params) {
        return call("requestEfinePenaltyUnpaid", params);
    }

    /** POST /rest/req_efine_penalty_paid */
    public ApickResult requestEfinePenaltyPaid(Map<String, ?> params) {
        return call("requestEfinePenaltyPaid", params);
    }

    /** POST /rest/req_efine_violation_check */
    public ApickResult requestEfineViolationCheck(Map<String, ?> params) {
        return call("requestEfineViolationCheck", params);
    }

    /** POST /rest/req_efine_accident_confirm */
    public ApickResult requestEfineAccidentConfirm(Map<String, ?> params) {
        return call("requestEfineAccidentConfirm", params);
    }

    /** POST /rest/req_efine_bundle */
    public ApickResult requestEfineBundle(Map<String, ?> params) {
        return call("requestEfineBundle", params);
    }

    /** POST /rest/req_employment_insurance_burden */
    public ApickResult requestEmploymentInsuranceBurden(Map<String, ?> params) {
        return call("requestEmploymentInsuranceBurden", params);
    }

    /** POST /rest/req_gwangju_water_bill */
    public ApickResult requestGwangjuWaterBill(Map<String, ?> params) {
        return call("requestGwangjuWaterBill", params);
    }

    /** POST /rest/req_tech_cert_verify */
    public ApickResult requestTechCertVerify(Map<String, ?> params) {
        return call("requestTechCertVerify", params);
    }

    /** POST /rest/req_social_insurance_workplace */
    public ApickResult requestSocialInsuranceWorkplace(Map<String, ?> params) {
        return call("requestSocialInsuranceWorkplace", params);
    }

    /** POST /rest/req_nhis_premium_status */
    public ApickResult requestNhisPremiumStatus(Map<String, ?> params) {
        return call("requestNhisPremiumStatus", params);
    }

    /** POST /rest/req_accident_free_7y */
    public ApickResult requestAccidentFree7y(Map<String, ?> params) {
        return call("requestAccidentFree7y", params);
    }

    /** POST /rest/req_franchise_sales_total */
    public ApickResult requestFranchiseSalesTotal(Map<String, ?> params) {
        return call("requestFranchiseSalesTotal", params);
    }

    /** POST /rest/req_biz_purchase_total */
    public ApickResult requestBizPurchaseTotal(Map<String, ?> params) {
        return call("requestBizPurchaseTotal", params);
    }

    /** POST /rest/req_consumer_usage_total */
    public ApickResult requestConsumerUsageTotal(Map<String, ?> params) {
        return call("requestConsumerUsageTotal", params);
    }

    /** POST /rest/req_standard_pay_history */
    public ApickResult requestStandardPayHistory(Map<String, ?> params) {
        return call("requestStandardPayHistory", params);
    }

    /** POST /rest/req_passport_status */
    public ApickResult requestPassportStatus(Map<String, ?> params) {
        return call("requestPassportStatus", params);
    }

    /** POST /rest/req_passport_history */
    public ApickResult requestPassportHistory(Map<String, ?> params) {
        return call("requestPassportHistory", params);
    }

    /** POST /rest/web_scrape */
    public ApickResult webScrape(Map<String, ?> params) {
        return call("webScrape", params);
    }

    /** POST /rest/web_reader */
    public ApickResult webReader(Map<String, ?> params) {
        return call("webReader", params);
    }

    /** POST /rest/web_map */
    public ApickResult webMap(Map<String, ?> params) {
        return call("webMap", params);
    }

    /** POST /rest/web_links */
    public ApickResult webLinks(Map<String, ?> params) {
        return call("webLinks", params);
    }

    /** POST /rest/web_metadata */
    public ApickResult webMetadata(Map<String, ?> params) {
        return call("webMetadata", params);
    }

    /** POST /rest/web_sitemap */
    public ApickResult webSitemap(Map<String, ?> params) {
        return call("webSitemap", params);
    }

    /** POST /rest/web_parse_pdf */
    public ApickResult webParsePdf(Map<String, ?> params) {
        return call("webParsePdf", params);
    }

    /** POST /rest/web_diff */
    public ApickResult webDiff(Map<String, ?> params) {
        return call("webDiff", params);
    }

    /** POST /rest/web_extract */
    public ApickResult webExtract(Map<String, ?> params) {
        return call("webExtract", params);
    }

    /** POST /rest/web_site_search */
    public ApickResult webSiteSearch(Map<String, ?> params) {
        return call("webSiteSearch", params);
    }

    /** POST /rest/web_search */
    public ApickResult webSearch(Map<String, ?> params) {
        return call("webSearch", params);
    }

    /** POST /rest/web_crawl */
    public ApickResult webCrawl(Map<String, ?> params) {
        return call("webCrawl", params);
    }

    /** POST /rest/web_batch_scrape */
    public ApickResult webBatchScrape(Map<String, ?> params) {
        return call("webBatchScrape", params);
    }

    /** POST /rest/price_watch */
    public ApickResult priceWatch(Map<String, ?> params) {
        return call("priceWatch", params);
    }

    /** POST /rest/subsidy_program */
    public ApickResult subsidyProgram(Map<String, ?> params) {
        return call("subsidyProgram", params);
    }

    /** POST /rest/company_news */
    public ApickResult companyNews(Map<String, ?> params) {
        return call("companyNews", params);
    }

    /** POST /rest/realestate_news */
    public ApickResult realestateNews(Map<String, ?> params) {
        return call("realestateNews", params);
    }

    /** GET /rest/web_jobs/status */
    public ApickResult getWebJob(Map<String, ?> params) {
        return call("getWebJob", params);
    }

    /** POST /rest/web_llmstxt */
    public ApickResult webLlmstxt(Map<String, ?> params) {
        return call("webLlmstxt", params);
    }

    /** POST /rest/web_research */
    public ApickResult webResearch(Map<String, ?> params) {
        return call("webResearch", params);
    }

    /** POST /rest/v1/scrape */
    public ApickResult firecrawlScrape(Map<String, ?> params) {
        return call("firecrawlScrape", params);
    }

    /** POST /rest/v1/map */
    public ApickResult firecrawlMap(Map<String, ?> params) {
        return call("firecrawlMap", params);
    }

    /** POST /rest/v1/crawl */
    public ApickResult firecrawlCrawl(Map<String, ?> params) {
        return call("firecrawlCrawl", params);
    }

    /** POST /rest/v1/search */
    public ApickResult firecrawlSearch(Map<String, ?> params) {
        return call("firecrawlSearch", params);
    }

    /** POST /rest/v1/batch/scrape */
    public ApickResult firecrawlBatchScrape(Map<String, ?> params) {
        return call("firecrawlBatchScrape", params);
    }

    /** POST /rest/v1/extract */
    public ApickResult firecrawlExtract(Map<String, ?> params) {
        return call("firecrawlExtract", params);
    }

    /** GET /rest/jina/search */
    public ApickResult jinaSearch(Map<String, ?> params) {
        return call("jinaSearch", params);
    }

    /** POST /rest/v2/llmstxt */
    public ApickResult firecrawlLlmstxt(Map<String, ?> params) {
        return call("firecrawlLlmstxt", params);
    }

    /** POST /rest/v2/deep-research */
    public ApickResult firecrawlDeepResearch(Map<String, ?> params) {
        return call("firecrawlDeepResearch", params);
    }

    /** POST /rest/r */
    public ApickResult jinaReaderPost(Map<String, ?> params) {
        return call("jinaReaderPost", params);
    }

    /** POST /rest/deepsearch/v1/chat/completions */
    public ApickResult jinaDeepSearch(Map<String, ?> params) {
        return call("jinaDeepSearch", params);
    }
}
