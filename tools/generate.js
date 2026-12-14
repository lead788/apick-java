'use strict';
// 서비스 목록(tools/services.json)에서 Java 클라이언트 메서드를 만든다. 사용: node tools/generate.js
const fs = require('fs');
const path = require('path');

const root = path.resolve(__dirname, '..');
const services = JSON.parse(fs.readFileSync(path.join(__dirname, 'services.json'), 'utf8'));
const dir = path.join(root, 'src/main/java/io/github/lead788/apick');
const RESERVED = new Set(['call', 'services', 'fromEnv', 'class', 'new', 'default', 'package', 'import', 'interface', 'switch', 'case']);
const PATH_ENDPOINTS = {
	courtAuctionJob: '/rest/court_auction_jobs/{jobId}',
	courtAuctionJobFile: '/rest/court_auction_jobs/{jobId}/file'
};

function javaName(name) {
	return RESERVED.has(name) ? name + 'Call' : name;
}

const seen = new Set();
const defs = services.map((s) => {
	if (seen.has(s.name)) throw new Error('중복 서비스 이름: ' + s.name);
	seen.add(s.name);
	return Object.assign({}, s, { endpoint: PATH_ENDPOINTS[s.name] || s.endpoint });
});

let svc = 'package io.github.lead788.apick;\n\nimport java.util.Collections;\nimport java.util.LinkedHashMap;\nimport java.util.Map;\n\n';
svc += '/** 서비스 목록(자동 생성, 수정하지 마세요). / Service table (generated; do not edit). */\nfinal class ApickServices {\n';
svc += '    static final Map<String, ApickServiceDef> ALL;\n\n    static {\n        Map<String, ApickServiceDef> m = new LinkedHashMap<>();\n';
for (const d of defs) {
	svc += `        m.put("${d.name}", new ApickServiceDef("${d.endpoint}", "${d.output}", "${d.method}", ${d.json}, ${d.timeoutMs}));\n`;
}
svc += '        ALL = Collections.unmodifiableMap(m);\n    }\n\n    private ApickServices() {\n    }\n}\n';
fs.writeFileSync(path.join(dir, 'ApickServices.java'), svc);

let c = 'package io.github.lead788.apick;\n\nimport java.util.Map;\n\n';
c += '/**\n * 에이픽 RESTful API 클라이언트(자동 생성). 요청 값은 REST 필드 이름 그대로 넘깁니다.\n * APICK RESTful API client (generated). Pass request values using the REST field names.\n */\n';
c += 'public final class ApickClient {\n    private final ApickHttp http;\n\n';
c += '    /** API 키로 만듭니다. / Create with an API key. */\n    public ApickClient(String apiKey) {\n        this(ApickOptions.builder().apiKey(apiKey).build());\n    }\n\n';
c += '    public ApickClient(ApickOptions options) {\n        this.http = new ApickHttp(options);\n    }\n\n';
c += '    /** 환경변수 APICK_API_KEY 로 만듭니다. / Create from the APICK_API_KEY environment variable. */\n    public static ApickClient fromEnv() {\n        return new ApickClient(ApickOptions.builder().build());\n    }\n\n';
c += '    /** 서비스 이름 목록과 호출 규격. / Service names and their call shapes. */\n    public static Map<String, ApickServiceDef> services() {\n        return ApickServices.ALL;\n    }\n\n';
c += '    /** 서비스 이름으로 호출합니다. / Call a service by name. */\n    public ApickResult call(String service, Map<String, ?> params) {\n        return call(service, params, null);\n    }\n\n';
c += '    /** 멱등 키를 지정해 호출합니다(같은 키의 재시도는 한 번만 처리). / Call with an idempotency key. */\n    public ApickResult call(String service, Map<String, ?> params, String idempotencyKey) {\n';
c += '        ApickServiceDef def = ApickServices.ALL.get(service);\n        if (def == null) throw new IllegalArgumentException("Unknown APICK service: " + service);\n        return http.call(service, def, params, idempotencyKey);\n    }\n';
for (const d of defs) {
	const note = d.output === 'json' ? '' : ' (' + d.output + ')';
	c += `\n    /** ${d.method} ${d.endpoint}${note} */\n    public ApickResult ${javaName(d.name)}(Map<String, ?> params) {\n        return call("${d.name}", params);\n    }\n`;
}
c += '}\n';
fs.writeFileSync(path.join(dir, 'ApickClient.java'), c);
console.log('generated', defs.length, 'services');
