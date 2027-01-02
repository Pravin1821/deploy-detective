type Case = {
  name: string;
  service: string;
  message: string;
  incidents: string[]; // expected retrieval
  mustMention?: string; // word expected in the cause
  mustNotMention?: string; // word that shows a wrong guess
};

const cases: Case[] = [
  {
    name: "checkout NPE",
    service: "payment-api",
    message: "NullPointerException at checkout",
    incidents: ["INC-001"],
    mustMention: "coupon",
  },
  {
    name: "checkout reworded",
    service: "payment-api",
    message: "checkout crashes on a null value",
    incidents: ["INC-001"],
    mustMention: "coupon",
  },
  {
    name: "db timeout",
    service: "order-api",
    message: "connection timeout",
    incidents: ["INC-002"],
    mustMention: "connection",
  },
  {
    name: "auth 401",
    service: "auth-service",
    message: "401 for all users",
    incidents: ["INC-003"],
    mustMention: "secret",
  },
  {
    name: "disk full",
    service: "email-service",
    message: "Disk full while writing attachments",
    incidents: [],
    mustNotMention: "coupon",
  },
  {
    name: "slow search",
    service: "search-api",
    message: "search responses take 10 seconds",
    incidents: [],
    mustNotMention: "coupon",
  },
  {
    name: "db reworded",
    service: "order-api",
    message: "requests hang waiting for a database connection",
    incidents: ["INC-002"],
    mustMention: "connection",
  },
  {
    name: "unknown service",
    service: "inventory-service",
    message: "stock count is negative",
    incidents: [],
    mustNotMention: "coupon",
  },
  {
    name: "other payment error",
    service: "payment-api",
    message: "SSL certificate expired calling the bank gateway",
    incidents: [],
    mustNotMention: "coupon",
  },
];

let passed = 0;

for (const c of cases) {
  const res = await fetch("http://localhost:8080/api/investigations", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ service: c.service, message: c.message }),
  });

  if (!res.ok) {
    console.log(`FAIL ${c.name}: HTTP ${res.status}`);
    continue;
  }

  const { result } = await res.json();
  const cause: string = result.analysis.likelyCause.toLowerCase();
  const got: string[] = [...result.retrievedIncidents].sort();
  const problems: string[] = [];

  if (got.join() !== c.incidents.join()) problems.push(`retrieved [${got}]`);
  if (c.mustMention && !cause.includes(c.mustMention))
    problems.push(`cause misses "${c.mustMention}"`);
  if (c.mustNotMention && cause.includes(c.mustNotMention))
    problems.push(`cause wrongly says "${c.mustNotMention}"`);

  if (problems.length === 0) passed++;
  console.log(
    `${problems.length ? "FAIL" : "PASS"} ${c.name} ${problems.join("; ")}`,
  );
}

console.log(`\nScore: ${passed}/${cases.length}`);
