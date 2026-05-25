const hero = document.getElementById("hero");
const spotlight = document.getElementById("heroSpotlight");
const form = document.getElementById("creditForm");
const dtiValue = document.getElementById("dtiValue");
const scoreValue = document.getElementById("scoreValue");
const riskValue = document.getElementById("riskValue");
const scoreDecision = document.getElementById("scoreDecision");
const finalDecision = document.getElementById("finalDecision");
const reasonList = document.getElementById("reasonList");
const formAlert = document.getElementById("formAlert");

if (hero && spotlight) {
  hero.addEventListener("mousemove", (event) => {
    const rect = hero.getBoundingClientRect();
    const x = event.clientX - rect.left;
    const y = event.clientY - rect.top;
    spotlight.style.setProperty("--mx", `${x}px`);
    spotlight.style.setProperty("--my", `${y}px`);
  });
}

const clamp = (value, min, max) => Math.min(Math.max(value, min), max);

const setFieldState = (name, status, message) => {
  if (!form) return;
  const input = form.querySelector(`[name="${name}"]`);
  if (!input) return;
  const label = input.closest("label");
  const help = label ? label.querySelector(`[data-field="${name}"]`) : null;

  if (label) {
    label.classList.remove("field-error", "field-success");
    if (status === "error") label.classList.add("field-error");
    if (status === "success") label.classList.add("field-success");
  }

  if (help) {
    help.textContent = message || "";
  }
};

const updateFormAlert = (messages) => {
  if (!formAlert) return;
  if (!form) {
    formAlert.textContent = "";
    return;
  }
  if (messages.length === 0) {
    formAlert.classList.remove("error");
    formAlert.classList.add("ok");
    formAlert.textContent = "All inputs look good. Ready to calculate.";
    return;
  }

  formAlert.classList.remove("ok");
  formAlert.classList.add("error");
  formAlert.textContent = messages[0];
};

const validateEligibility = () => {
  if (!form) return;
  const data = new FormData(form);
  const income = Number(data.get("income"));
  const expenses = Number(data.get("expenses"));
  const existingLoans = Number(data.get("existingLoans"));
  const creditHistory = Number(data.get("creditHistory"));
  const defaults = Number(data.get("defaults"));
  const employment = data.get("employment");
  const emi = Number(data.get("emi"));
  const age = Number(data.get("age"));
  const incomeProof = data.get("incomeProof") === "on";

  const messages = [];
  const dti = income > 0 ? (expenses / income) * 100 : 0;
  const remainingIncome = income - expenses;

  if (income >= 15000) {
    setFieldState("income", "success", "Meets minimum income.");
  } else {
    setFieldState("income", "error", "Income must be at least Rs 15000.");
    messages.push("Income below Rs 15000.");
  }

  if (income === 0 && expenses > 0) {
    setFieldState("expenses", "error", "Expenses cannot exceed income when income is 0.");
    messages.push("Expenses exceed income.");
  } else {
    setFieldState("expenses", "success", `DTI: ${dti.toFixed(1)}%`);
  }

  if (dti <= 45) {
    setFieldState("expenses", "success", `DTI: ${dti.toFixed(1)}% (OK)`);
  } else if (income > 0) {
    setFieldState("expenses", "error", `DTI: ${dti.toFixed(1)}% (too high)`);
    messages.push("DTI exceeds 45%.");
  }

  if (existingLoans <= 2) {
    setFieldState("existingLoans", "success", "Within limit (<= 2).");
  } else {
    setFieldState("existingLoans", "error", "Too many existing loans.");
    messages.push("Existing loans > 2.");
  }

  if (defaults === 0) {
    setFieldState("defaults", "success", "No defaults found.");
  } else {
    setFieldState("defaults", "error", "Defaults must be 0.");
    messages.push("Defaults found.");
  }

  if (creditHistory >= 6) {
    setFieldState("creditHistory", "success", "Credit history >= 6 months.");
  } else {
    setFieldState("creditHistory", "error", "Credit history must be >= 6 months.");
    messages.push("Credit history below 6 months.");
  }

  if (employment === "employed") {
    setFieldState("employment", "success", "Employment verified.");
  } else {
    setFieldState("employment", "error", "Applicant is unemployed.");
    messages.push("Unemployed applicant.");
  }

  if (remainingIncome >= emi) {
    setFieldState("emi", "success", "EMI affordable.");
  } else {
    setFieldState("emi", "error", "EMI exceeds remaining income.");
    messages.push("EMI not affordable.");
  }

  if (age >= 21 && age <= 60) {
    setFieldState("age", "success", "Age within 21-60.");
  } else {
    setFieldState("age", "error", "Age must be between 21 and 60.");
    messages.push("Age outside 21-60.");
  }

  if (!incomeProof) {
    messages.push("Income proof missing.");
  }

  updateFormAlert(messages);
};

const computeScoreDecision = (score) => {
  if (score >= 750) return "Approve";
  if (score >= 650) return "Conditional Approve";
  if (score >= 500) return "High Risk";
  return "Reject";
};

if (form) {
  validateEligibility();
  form.addEventListener("input", validateEligibility);
  form.addEventListener("change", validateEligibility);
  form.addEventListener("submit", (event) => {
  event.preventDefault();

  const data = new FormData(form);
  const income = Number(data.get("income"));
  const expenses = Number(data.get("expenses"));
  const existingLoans = Number(data.get("existingLoans"));
  const creditHistory = Number(data.get("creditHistory"));
  const defaults = Number(data.get("defaults"));
  const employment = data.get("employment");
  const emi = Number(data.get("emi"));
  const age = Number(data.get("age"));
  const incomeProof = data.get("incomeProof") === "on";

  const dti = income === 0 ? 100 : (expenses / income) * 100;
  const remainingIncome = income - expenses;
  const savings = remainingIncome;

  let score = 650;
  const reasons = [];
  let minorIssues = 0;
  let majorIssues = 0;

  if (income >= 15000) {
    score += 50;
  } else {
    score -= 80;
    reasons.push("Income below Rs 15000");
    majorIssues += 1;
  }

  if (dti <= 45) {
    score += 40;
  } else {
    score -= 60;
    reasons.push("DTI exceeds 45%");
    majorIssues += 1;
  }

  if (defaults === 0) {
    score += 50;
  } else {
    score -= 100;
    reasons.push("Previous defaults found");
    majorIssues += 1;
  }

  if (creditHistory >= 6) {
    score += 30;
  } else {
    score -= 40;
    reasons.push("Credit history below 6 months");
    majorIssues += 1;
  }

  if (existingLoans <= 2) {
    score += 20;
  } else {
    score -= 30;
    reasons.push("Too many existing loans");
    minorIssues += 1;
  }

  if (savings >= 10000) {
    score += 20;
  } else {
    score -= 20;
    reasons.push("Savings below Rs 10000");
    minorIssues += 1;
  }

  if (employment === "employed") {
    score += 20;
  } else {
    score -= 20;
    reasons.push("Applicant is unemployed");
    minorIssues += 1;
  }

  if (remainingIncome >= emi) {
    score += 20;
  } else {
    score -= 40;
    reasons.push("EMI not affordable from remaining income");
    majorIssues += 1;
  }

  if (age >= 21 && age <= 60) {
    score += 10;
  } else {
    score -= 40;
    reasons.push("Age outside 21-60 range");
    majorIssues += 1;
  }

  if (!incomeProof) {
    score = 300;
    reasons.push("Missing income proof");
    majorIssues += 1;
  }

  score = clamp(score, 300, 900);

  const scoreDecisionText = computeScoreDecision(score);

  const coreRulesPass =
    income >= 15000 &&
    dti <= 45 &&
    defaults === 0 &&
    creditHistory >= 6 &&
    existingLoans <= 2;

  let riskCategory = "Medium Risk";
  if (majorIssues === 0 && minorIssues === 0) {
    riskCategory = "Low Risk";
  } else if (majorIssues > 0) {
    riskCategory = "High Risk";
  }

  let finalDecisionText = "Reject";
  if (!incomeProof) {
    finalDecisionText = "Reject";
  } else if (coreRulesPass && majorIssues === 0) {
    finalDecisionText = "Approve";
  } else if (majorIssues === 0) {
    finalDecisionText = "Medium Risk";
  }

  dtiValue.textContent = `${dti.toFixed(1)}%`;
  scoreValue.textContent = score.toString();
  riskValue.textContent = riskCategory;
  scoreDecision.textContent = scoreDecisionText;
  finalDecision.textContent = finalDecisionText;

    reasonList.innerHTML = "";
    if (reasons.length === 0) {
      const item = document.createElement("li");
      item.textContent = "All rules satisfied";
      reasonList.appendChild(item);
    } else {
      reasons.forEach((reason) => {
        const item = document.createElement("li");
        item.textContent = reason;
        reasonList.appendChild(item);
      });
    }
  });
}

const attachRipple = (button) => {
  button.addEventListener("click", (event) => {
    const rect = button.getBoundingClientRect();
    const size = Math.max(rect.width, rect.height) * 2;
    const x = event.clientX - rect.left - size / 2;
    const y = event.clientY - rect.top - size / 2;

    const ripple = document.createElement("span");
    ripple.className = "ripple-js";
    ripple.style.width = `${size}px`;
    ripple.style.height = `${size}px`;
    ripple.style.left = `${x}px`;
    ripple.style.top = `${y}px`;
    ripple.style.setProperty("--ripple-duration", "600ms");

    button.appendChild(ripple);
    ripple.addEventListener("animationend", () => ripple.remove());
  });
};

document.querySelectorAll(".ripple-button").forEach((button) => {
  attachRipple(button);
});

const root = document.documentElement;
const themeToggle = document.getElementById("themeToggle");

const setTheme = (mode) => {
  if (mode === "dark") {
    root.classList.add("dark");
  } else {
    root.classList.remove("dark");
  }

  if (themeToggle) {
    const label = mode === "dark" ? "Dark" : "Light";
    themeToggle.setAttribute("data-mode", label);
  }
};

const storedTheme = localStorage.getItem("theme");
if (storedTheme) {
  setTheme(storedTheme);
} else {
  const prefersDark = window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches;
  setTheme(prefersDark ? "dark" : "light");
}

if (themeToggle) {
  themeToggle.addEventListener("click", () => {
    const nextTheme = root.classList.contains("dark") ? "light" : "dark";
    localStorage.setItem("theme", nextTheme);
    setTheme(nextTheme);
  });
}
