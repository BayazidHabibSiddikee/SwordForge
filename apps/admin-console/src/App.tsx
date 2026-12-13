import { useMemo, useState } from "react";
import type { ReactNode } from "react";
import {
  Activity, ArrowUpRight, BadgeDollarSign, Bell, BookOpen, ChevronDown,
  CircleHelp, CreditCard, FileText, Gauge, LayoutDashboard, LockKeyhole,
  MoreHorizontal, Search, Settings2, ShieldCheck, Users, WalletCards, Zap
} from "lucide-react";

type Page = "Overview" | "Users" | "Subscriptions" | "Products & plans" | "AI usage" | "Provider costs" | "Access & security" | "Audit log";
const items: { page: Page; icon: typeof LayoutDashboard; group: string }[] = [
  { page: "Overview", icon: LayoutDashboard, group: "Workspace" },
  { page: "Users", icon: Users, group: "Manage" },
  { page: "Subscriptions", icon: CreditCard, group: "Manage" },
  { page: "Products & plans", icon: WalletCards, group: "Manage" },
  { page: "AI usage", icon: Zap, group: "Operations" },
  { page: "Provider costs", icon: Activity, group: "Operations" },
  { page: "Access & security", icon: ShieldCheck, group: "Security" },
  { page: "Audit log", icon: FileText, group: "Security" }
];
const users = [
  { id: "usr_•••81", product: "MechaSim", plan: "Free core", state: "Core access", usage: "—" },
  { id: "usr_•••24", product: "SwordForge", plan: "Free core", state: "Core access", usage: "—" },
  { id: "usr_•••07", product: "MechaSim", plan: "AI Starter", state: "Sample only", usage: "2 / 3" },
  { id: "usr_•••52", product: "SwordForge", plan: "AI Starter", state: "Sample only", usage: "1 / 3" }
];

export default function App() {
  const [page, setPage] = useState<Page>("Overview");
  const [query, setQuery] = useState("");
  const [notice, setNotice] = useState("Prototype mode — no live billing, customer data or AI provider is connected.");
  const filtered = useMemo(() => users.filter((user) => (user.id + user.product + user.plan).toLowerCase().includes(query.toLowerCase())), [query]);
  const action = (name: string) => setNotice(name + " is a planned control. It will activate after the authenticated platform API is implemented.");
  return <div className="shell">
    <aside className="sidebar">
      <div className="brand"><div className="brand-mark">S</div><div><b>SWORDHALL</b><small>CONTROL CENTER</small></div></div>
      <div className="workspace"><div className="workspace-icon">SH</div><div><b>Founder workspace</b><small>Multi-product platform</small></div><ChevronDown size={15}/></div>
      {["Workspace", "Manage", "Operations", "Security"].map((group) => <div className="nav-group" key={group}>
        <div className="nav-label">{group}</div>
        {items.filter((item) => item.group === group).map(({ page: target, icon: Icon }) => <button type="button" key={target} className={"nav-item " + (page === target ? "active" : "")} onClick={() => setPage(target)}><Icon size={17}/>{target}</button>)}
      </div>)}
      <div className="sidebar-bottom"><div className="support"><CircleHelp size={18}/><div><b>Platform guide</b><small>Architecture and launch checklist</small></div></div><div className="profile"><div className="avatar">BH</div><div><b>Owner account</b><small>Administrator preview</small></div><MoreHorizontal size={18}/></div></div>
    </aside>
    <main className="main">
      <header className="topbar"><div className="crumb">Control Center <span>/</span> <b>{page}</b></div><div className="top-actions"><label className="search"><Search size={15}/><input value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Search sample users…"/><kbd>⌘ K</kbd></label><button className="icon-button" onClick={() => action("Notifications")} type="button" aria-label="Notifications"><Bell size={17}/></button><span className="environment">● Prototype</span></div></header>
      <div className="content">
        <div className="banner"><LockKeyhole size={18}/><div><b>Prototype — not connected to production</b><small>Displayed records are sample data. Payment, user and AI actions are intentionally disabled.</small></div></div>
        {page === "Overview" && <Overview action={action} setPage={setPage}/>}
        {page === "Users" && <UsersPage users={filtered} action={action}/>}
        {page === "Subscriptions" && <EmptyPage eyebrow="BILLING" title="Subscriptions" description="Future optional AI subscriptions across MechaSim and SwordForge." icon={CreditCard} message="Billing events will appear after a provider adapter, verified webhooks and a subscription database are implemented." action={action}/>}
        {page === "Products & plans" && <Plans action={action}/>}
        {page === "AI usage" && <EmptyPage eyebrow="AI OPERATIONS" title="AI usage" description="Tasks, tokens, credits, limits and reset dates from the server-side ledger." icon={Gauge} message="Reserve credits before execution and settle the ledger using actual provider usage after completion." action={action}/>}
        {page === "Provider costs" && <EmptyPage eyebrow="FINOPS" title="Provider costs" description="Measure actual AI costs before setting plan prices." icon={BadgeDollarSign} message="Provider telemetry and hard spending caps are required before launching paid AI." action={action}/>}
        {page === "Access & security" && <Security action={action}/>}
        {page === "Audit log" && <EmptyPage eyebrow="GOVERNANCE" title="Audit log" description="Track changes to users, billing, entitlements and credit balances." icon={FileText} message="Audit events will be recorded by the backend when privileged operations are implemented." action={action}/>}
        <div className="notice"><span/> {notice}</div>
      </div>
    </main>
  </div>;
}

function Heading({ eyebrow, title, description, action }: { eyebrow: string; title: string; description: string; action?: ReactNode }) {
  return <div className="heading"><div><small>{eyebrow}</small><h1>{title}</h1><p>{description}</p></div>{action}</div>;
}
function Metric({ title, note, icon: Icon }: { title: string; note: string; icon: typeof Users }) {
  return <div className="metric"><div>{title}<Icon size={16}/></div><strong>—</strong><small>{note}</small></div>;
}
function Overview({ action, setPage }: { action: (name: string) => void; setPage: (page: Page) => void }) {
  return <>
    <Heading eyebrow="PLATFORM OVERVIEW" title="Good morning, founder." description="A single place to operate optional services across your products." action={<button className="secondary" onClick={() => action("Export overview")} type="button"><FileText size={15}/> Export overview</button>}/>
    <div className="metrics">
      <Metric title="Registered users" note="Connect identity service" icon={Users}/>
      <Metric title="Active subscriptions" note="Connect billing provider" icon={CreditCard}/>
      <Metric title="AI jobs this month" note="Connect usage ledger" icon={Zap}/>
      <Metric title="Provider expenditure" note="Connect provider metering" icon={BadgeDollarSign}/>
    </div>
    <div className="section-head"><div><h2>Products</h2><p>Core access remains free across both products.</p></div><button className="text-button" onClick={() => setPage("Products & plans")} type="button">Manage products <ArrowUpRight size={14}/></button></div>
    <div className="products">{["MechaSim|Engineering simulation and MCP", "SwordForge|Local files and study workspace"].map((entry) => { const parts = entry.split("|"); return <div className="product" key={parts[0]}><div className="product-mark">{parts[0] === "MechaSim" ? "M" : "SF"}</div><div><b>{parts[0]}</b><small>{parts[1]}</small></div><span>Core stays free</span></div>; })}</div>
    <div className="section-head"><div><h2>Operations snapshot</h2><p>Connect the backend to populate real metrics.</p></div><span className="tag">No data source</span></div>
    <div className="panels"><div className="panel"><h3>Usage activity</h3><div className="empty"><Gauge size={23}/><b>Waiting for usage events</b><small>Analytics will appear after the server-side ledger is connected.</small></div></div><div className="panel"><h3>Platform activity</h3><ActivityLine icon={BookOpen} title="SwordForge core" detail="Local-first product · Free"/><ActivityLine icon={Settings2} title="MechaSim core" detail="Simulation and MCP · Free"/><ActivityLine icon={LockKeyhole} title="Billing" detail="Not configured"/></div></div>
  </>;
}
function ActivityLine({ icon: Icon, title, detail }: { icon: typeof Users; title: string; detail: string }) {
  return <div className="activity-line"><Icon size={16}/><div><b>{title}</b><small>{detail}</small></div></div>;
}
function UsersPage({ users: rows, action }: { users: typeof users; action: (name: string) => void }) {
  return <>
    <Heading eyebrow="IDENTITY" title="Users" description="Inspect accounts and product access. Real account data is not connected." action={<button className="primary" onClick={() => action("Invite user")} type="button"><Users size={15}/> Invite user</button>}/>
    <div className="panel table-panel"><div className="panel-head"><b>Sample accounts</b><span className="tag">Sample only</span></div><div className="table-scroll"><table><thead><tr><th>Account</th><th>Product</th><th>Plan</th><th>Access</th><th>AI allowance</th><th/></tr></thead><tbody>{rows.map((user) => <tr key={user.id}><td className="mono">{user.id}</td><td>{user.product}</td><td>{user.plan}</td><td>{user.state}</td><td>{user.usage}</td><td><button className="icon-button" onClick={() => action("Open account " + user.id)} type="button" aria-label="Open account"><MoreHorizontal size={15}/></button></td></tr>)}</tbody></table></div>{rows.length === 0 && <p className="empty-message">No sample account matches your search.</p>}</div>
  </>;
}
function Plans({ action }: { action: (name: string) => void }) {
  const plans = [{ name: "Core", price: "Free", desc: "Full local product experience", features: ["MechaSim simulation and MCP", "SwordForge file browsing and study", "Local projects and documents"], flag: "Always free" },{ name: "AI Starter", price: "Later", desc: "Small allowance for occasional AI tasks", features: ["Small monthly task allowance", "Basic document assistance", "Usage and reset visibility"], flag: "Planned" },{ name: "AI Plus", price: "Later", desc: "More capacity for multi-step work", features: ["Larger task allowance", "Document and presentation workflows", "Priority job queue"], flag: "Planned" }];
  return <><Heading eyebrow="CATALOGUE" title="Products & plans" description="Keep core engineering and file-management features free."/><div className="plan-grid">{plans.map((plan) => <div className="plan" key={plan.name}><span className="tag">{plan.flag}</span><h2>{plan.name}</h2><strong>{plan.price}</strong><p>{plan.desc}</p><ul>{plan.features.map((feature) => <li key={feature}>{feature}</li>)}</ul><button className="secondary full" onClick={() => action("Edit " + plan.name + " plan")} type="button">Edit plan <Settings2 size={14}/></button></div>)}</div></>;
}
function EmptyPage({ eyebrow, title, description, icon: Icon, message, action }: { eyebrow: string; title: string; description: string; icon: typeof Users; message: string; action: (name: string) => void }) {
  return <><Heading eyebrow={eyebrow} title={title} description={description}/><div className="panel empty-page"><Icon size={28}/><h2>{title} not connected</h2><p>{message}</p><button className="secondary" onClick={() => action("Configure " + title)} type="button">View implementation checklist</button></div></>;
}
function Security({ action }: { action: (name: string) => void }) {
  const rows = [["Administrator MFA","Required before production access","Not configured"],["Server-side role checks","Owner, support and read-only roles","Not implemented"],["Webhook signatures","Required for billing events","Not implemented"],["Append-only audit history","Record privileged changes","Planned"]];
  return <><Heading eyebrow="SECURITY" title="Access & security" description="Production admin controls must be enforced by the backend, not the browser."/><div className="panel security">{rows.map((row) => <div className="security-row" key={row[0]}><ShieldCheck size={18}/><div><b>{row[0]}</b><small>{row[1]}</small></div><span>{row[2]}</span></div>)}</div><button className="secondary" onClick={() => action("Configure security")} type="button">Review security checklist</button></>;
}
