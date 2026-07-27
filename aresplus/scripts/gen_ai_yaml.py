import json
import os
import re
from collections import defaultdict

# Load API data
INPUT_FILE = r"C:\Users\mayongzhi\.claude\projects\C--Users-mayongzhi-IdeaProjects-aresplus\187c94c6-e892-4595-aa2f-012a7ad48122\tool-results\mcp-sh_apicenter-get_api_list-1780323726405.txt"
OUTPUT_DIR = r"C:\Users\mayongzhi\IdeaProjects\aresplus\elements\AI"

with open(INPUT_FILE, 'r', encoding='utf-8') as f:
    data = json.loads(f.read())

api_list = data['apiList']
print(f"Total APIs loaded: {len(api_list)}")

# Domain classification rules
DOMAIN_RULES = [
    ("negotiate-repayment", ["/negotiate/"]),
    ("reduction", ["/reduction/"]),
    ("case-management", [
        "/case/",
        "/api/telCaseManageController/",
        "/api/medCaseManageController/",
        "/api/outSourceCase/",
        "/api/caseTurnRecordController/",
    ]),
    ("ai-assist", [
        "/api/aiassist/",
        "/api/ai/",
        "/api/mcp/",
    ]),
    ("notary", ["/api/notary/"]),
    ("work-order", [
        "/work/order/",
        "/workOrder/",
    ]),
    ("sms", [
        "/api/smsRecord/",
        "/api/smsSend/",
        "/api/smsTemplate/",
    ]),
    ("user-role-auth", [
        "/login/",
        "/api/user/",
        "/user/manage/",
        "/api/userManage/",
        "/api/roleController/",
        "/face/recognize/",
        "/api/faceRecognize/",
        "/valid/code/",
        "/api/validCode/",
        "/api/system/",
    ]),
]


def classify_api(url):
    """Classify API into domain based on URL prefix."""
    path = url
    if path.startswith("/aresplus/"):
        path = path[len("/aresplus/"):]
    path = "/" + path

    for domain, prefixes in DOMAIN_RULES:
        for prefix in prefixes:
            if path.startswith(prefix):
                return domain
    return "other"


# Group APIs by domain
domains = defaultdict(list)
for api in api_list:
    domain = classify_api(api['url'])
    domains[domain].append(api)

print("\nDomain distribution:")
for domain, apis in sorted(domains.items(), key=lambda x: -len(x[1])):
    print(f"  {domain}: {len(apis)} APIs")


def url_to_snake(url):
    """Convert URL path to snake_case name."""
    path = url
    if path.startswith("/aresplus/"):
        path = path[len("/aresplus/"):]
    path = path.strip("/")
    snake = re.sub(r'[/\-{}]', '_', path)
    snake = re.sub(r'_+', '_', snake)
    snake = snake.strip('_')
    return snake


def flatten_params(params, prefix="", max_depth=3, depth=0):
    """Flatten parameter tree into dotted notation."""
    result = []
    if not params:
        return result

    for p in params:
        name = p.get('name', '')
        ptype = p.get('type', 'string')
        desc = p.get('description', '') or ''
        required = p.get('required', False)
        children = p.get('children', [])

        if prefix:
            full_name = f"{prefix}.{name}"
        else:
            full_name = name

        entry = {
            'name': full_name,
            'type': ptype,
            'desc': desc,
        }
        if required:
            entry['required'] = True

        result.append(entry)

        if children and depth < max_depth:
            child_entries = flatten_params(children, full_name, max_depth, depth + 1)
            result.extend(child_entries)
        elif children and depth >= max_depth:
            result[-1]['desc'] += f"  # ... {len(children)} nested fields"

    return result


def yaml_escape(s):
    """Escape string for YAML value."""
    if not s:
        return '""'
    s = str(s)
    if any(c in s for c in [':', '#', '{', '}', '[', ']', ',', '&', '*', '?', '|', '-', '<', '>', '=', '!', '%', '@', '`', '"', "'", '\n']):
        s = s.replace('"', '\\"')
        return f'"{s}"'
    return f'"{s}"'


def format_schema_yaml(params, indent=10, max_fields=50):
    """Format flattened params as YAML schema block."""
    if not params:
        return " " * indent + "{}"

    flat = flatten_params(params)
    lines = []
    sp = " " * indent

    if len(flat) > max_fields:
        top_level = [p for p in flat if '.' not in p['name']]
        for p in top_level:
            req_str = " [required]" if p.get('required') else ""
            desc_str = f"  # {p['desc']}" if p['desc'] else ""
            lines.append(f'{sp}{p["name"]}: "{p["type"]}{req_str}"{desc_str}')
        lines.append(f'{sp}# ... {len(flat) - len(top_level)} more nested fields (total {len(flat)} fields)')
    else:
        for p in flat:
            req_str = " [required]" if p.get('required') else ""
            desc_str = f"  # {p['desc']}" if p['desc'] else ""
            lines.append(f'{sp}{p["name"]}: "{p["type"]}{req_str}"{desc_str}')

    return "\n".join(lines)


DOMAIN_LABELS = {
    "negotiate-repayment": "协商还款域",
    "reduction": "减免域",
    "case-management": "案件管理域",
    "ai-assist": "AI辅助域",
    "notary": "公证域",
    "work-order": "工单域",
    "sms": "短信域",
    "user-role-auth": "用户角色权限域",
    "other": "其他域",
}

# Spring @ModelAttribute LoginUser fields — auto-injected from session, not real query params
LOGIN_USER_FIELDS = {
    "userName", "realName", "userId", "token", "companyCode", "roleIds",
    "deptId", "deptName", "deptCode", "hashCode", "avatar", "departmentType",
    "principalName", "principalId", "deptNo", "userCode", "handCode",
    "isAdmin", "userStatus", "ticket", "agentId", "agentExt", "caseSwitch",
    "isDel", "passwordOverdueDay", "isOpenPaste", "uid", "deptIds",
    "dataAuthDeptIds", "deptInAllUserId", "deptAllUserId", "isSystem",
    "callAssistInfo", "callAssistType", "selectTenantCode", "ownTenants",
    "dataAuth",
}


def is_login_user_query(query_params):
    """Detect if query params are Spring LoginUser session-injected fields."""
    if not query_params:
        return False
    names = {q.get('name', '') for q in query_params}
    # If more than 50% of query params match LoginUser fields, treat as session-injected
    overlap = names & LOGIN_USER_FIELDS
    return len(overlap) > len(names) * 0.5


def filter_query_params(query_params):
    """Remove LoginUser session-injected fields, keep only real query params."""
    if not query_params:
        return []
    if is_login_user_query(query_params):
        real_params = [q for q in query_params if q.get('name', '') not in LOGIN_USER_FIELDS]
        return real_params
    return query_params


def generate_domain_yaml(domain, apis):
    """Generate YAML content for a domain."""
    apis.sort(key=lambda a: a['url'])
    label = DOMAIN_LABELS.get(domain, f"{domain}域")

    lines = []
    lines.append(f"# AI 接口要素 — {label}")
    lines.append(f"# 来源: MCP API Center (get_api_list)")
    lines.append(f"app: aresplus")
    lines.append(f"tech_stack: http")
    lines.append(f'description: "{label}全部REST接口（API Center ONLINE状态，共{len(apis)}个接口）"')
    lines.append(f"maturity: L3")
    lines.append(f"")
    lines.append(f"apis:")

    for api in apis:
        api_name = api.get('apiName', '')
        url = api.get('url', '')
        method = api.get('method', 'POST')
        api_id = api.get('apiId', '')
        task_no = api.get('taskNo', '')
        snake = url_to_snake(url)

        endpoint = url
        if endpoint.startswith("/aresplus"):
            endpoint = endpoint[len("/aresplus"):]

        lines.append(f"  - code: AI_aresplus_{snake}")
        lines.append(f'    name: {yaml_escape(api_name)}')
        lines.append(f'    desc: {yaml_escape(api_name)}')
        lines.append(f"    meta_data:")
        lines.append(f"      method: {method}")
        lines.append(f"      endpoint: {endpoint}")
        lines.append(f"      api_id: {api_id}")
        if task_no:
            lines.append(f"      task_no: {task_no}")
        lines.append(f"      api_status: ONLINE")

        # Request section
        lines.append(f"    request:")
        has_request_content = False

        # Headers
        headers = api.get('headers', [])
        if headers:
            has_request_content = True
            lines.append(f"      headers:")
            for h in headers:
                hname = h.get('name', '')
                hrequired = h.get('required', False)
                hdesc = h.get('description', '') or ''
                req_str = " [required]" if hrequired else ""
                desc_str = f"  # {hdesc}" if hdesc else ""
                lines.append(f'        {hname}: "string{req_str}"{desc_str}')

        # Query params (filter out Spring LoginUser session-injected fields)
        query = api.get('query', [])
        real_query = filter_query_params(query)
        if query and not real_query:
            # All query params were LoginUser fields — note it
            has_request_content = True
            lines.append(f"      query:  # LoginUser session-injected (auto), no explicit query params")
        elif real_query:
            has_request_content = True
            lines.append(f"      query:")
            for q in real_query:
                qname = q.get('name', '')
                qtype = q.get('type', 'string')
                qrequired = q.get('required', False)
                qdesc = q.get('description', '') or ''
                req_str = " [required]" if qrequired else ""
                desc_str = f"  # {qdesc}" if qdesc else ""
                lines.append(f'        {qname}: "{qtype}{req_str}"{desc_str}')

        # Body
        rb = api.get('reqBody', {})
        if rb:
            media_type = rb.get('mediaType', 'application/json')
            schema = rb.get('schema', {})
            if schema:
                params = schema.get('parameters', [])
                if params:
                    has_request_content = True
                    lines.append(f"      body:")
                    lines.append(f"        content_type: {media_type}")
                    lines.append(f"        schema:")
                    schema_str = format_schema_yaml(params, indent=10, max_fields=50)
                    lines.append(schema_str)

        if not has_request_content:
            # Remove the empty "request:" line and replace with empty
            pass  # Keep request: with nothing below — that's valid YAML

        # Response section
        responses = api.get('responses', [])
        lines.append(f"    response:")
        if responses:
            for resp in responses:
                code = resp.get('code', 200)
                rschema = resp.get('schema', {})
                if rschema:
                    rparams = rschema.get('parameters', [])
                    if rparams:
                        lines.append(f"      status:")
                        lines.append(f"        {code}:")
                        lines.append(f"          schema:")
                        schema_str = format_schema_yaml(rparams, indent=12, max_fields=30)
                        lines.append(schema_str)
                    else:
                        lines.append(f"      status:")
                        lines.append(f"        {code}:")
                        lines.append(f"          schema: {{}}")
                else:
                    lines.append(f"      status:")
                    lines.append(f"        {code}:")
                    lines.append(f"          schema: {{}}")
        else:
            lines.append(f"      status:")
            lines.append(f"        200:")
            lines.append(f"          schema: {{}}")

        lines.append(f"    dependencies: []")
        lines.append(f"")

    return "\n".join(lines)


# Generate YAML files
os.makedirs(OUTPUT_DIR, exist_ok=True)

for domain, apis in sorted(domains.items()):
    content = generate_domain_yaml(domain, apis)
    filepath = os.path.join(OUTPUT_DIR, f"{domain}.yaml")
    with open(filepath, 'w', encoding='utf-8') as f:
        f.write(content)
    print(f"Written: {domain}.yaml ({len(apis)} APIs, {len(content)} bytes)")

print("\nDone! All domain YAML files generated.")
