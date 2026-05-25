// Wait for the HTML to fully load before attaching the script
document.addEventListener("DOMContentLoaded", () => {
  const hero = document.getElementById("hero");
  const spotlight = document.getElementById("heroSpotlight");
  const form = document.getElementById("creditForm");

  // Output Elements
  const scoreValue = document.getElementById("scoreValue");
  const interestRateValue = document.getElementById("interestRateValue");
  const proposedEmiValue = document.getElementById("proposedEmiValue");
  const totalMonthlyDebtValue = document.getElementById("totalMonthlyDebtValue");
  const dtiValue = document.getElementById("dtiValue");
  const capacityTierValue = document.getElementById("capacityTierValue");
  const finalDecision = document.getElementById("finalDecision");
  const knockoutList = document.getElementById("knockoutList");
  const reasonList = document.getElementById("reasonList");

  // Hero Spotlight Effect
  if (hero && spotlight) {
    hero.addEventListener("mousemove", (event) => {
      const rect = hero.getBoundingClientRect();
      const x = event.clientX - rect.left;
      const y = event.clientY - rect.top;
      spotlight.style.setProperty("--mx", `${x}px`);
      spotlight.style.setProperty("--my", `${y}px`);
    });
  }

  // Math Helpers
  const clamp = (value, min, max) => Math.min(Math.max(value, min), max);

  const calculateEMI = (principal, annualRate, months) => {
    const r = (annualRate / 12) / 100;
    if (r === 0) return principal / months;
    return (principal * r * Math.pow(1 + r, months)) / (Math.pow(1 + r, months) - 1);
  };

  // Form Submission Logic
  if (form) {
    form.addEventListener("submit", (event) => {
      // 1. STOP THE PAGE FROM REFRESHING
      event.preventDefault();

      try {
        const data = new FormData(form);

        // Parse Inputs
        const monthlyIncome = Number(data.get("monthly_income"));
        const existingEmis = Number(data.get("existing_emis"));
        const currentEmployerTenure = Number(data.get("current_employer_tenure_months"));
        const recentDefaults = Number(data.get("recent_defaults"));
        const bouncedPayments = Number(data.get("bounced_payments_6m"));
        const pastSettlements = data.get("past_settlements") === "on";
        const loanAmount = Number(data.get("loan_amount"));
        const tenureMonths = Number(data.get("tenure_months"));

        // STEP 1: CALCULATE PROPRIETARY CREDIT SCORE
        let generatedScore = 600; // Starting baseline

        if (monthlyIncome >= 25000) generatedScore += 50;
        else if (monthlyIncome >= 15000) generatedScore += 20;
        else generatedScore -= 50;

        if (currentEmployerTenure >= 12) generatedScore += 40;
        else if (currentEmployerTenure < 6) generatedScore -= 40;

        if (recentDefaults === 0) generatedScore += 100;
        else generatedScore -= 150;

        if (bouncedPayments === 0) generatedScore += 40;
        else generatedScore -= 60;

        if (pastSettlements) generatedScore -= 100;
        else generatedScore += 30;

        const finalCreditScore = clamp(generatedScore, 300, 900);

        // STEP 2: ASSIGN INTEREST RATE BASED ON RISK
        let assignedInterestRate = 18.0;
        if (finalCreditScore >= 750) assignedInterestRate = 10.5;
        else if (finalCreditScore >= 700) assignedInterestRate = 12.0;
        else if (finalCreditScore >= 650) assignedInterestRate = 14.5;

        // STEP 3: RUN THE UNDERWRITING MATH
        const proposedEmi = calculateEMI(loanAmount, assignedInterestRate, tenureMonths);
        const totalMonthlyObligations = proposedEmi + existingEmis;
        const dti = monthlyIncome > 0 ? (totalMonthlyObligations / monthlyIncome) * 100 : 100;

        // STEP 4: PHASE 1 KNOCKOUT RULES
        const knockoutFailures = [];
        if (recentDefaults > 0) knockoutFailures.push("Recent defaults > 0 in last 12-24 months");
        if (pastSettlements) knockoutFailures.push("Past loans marked as Settled/Written-off");
        if (finalCreditScore < 650) knockoutFailures.push(`Calculated Score (${finalCreditScore}) is below 650`);
        if (monthlyIncome < 15000) knockoutFailures.push("Monthly income is below ₹15,000 threshold");
        if (currentEmployerTenure < 6) knockoutFailures.push("Job stability is under 6 months");
        if (bouncedPayments > 1) knockoutFailures.push("More than 1 bounced payment in last 6 months");

        // STEP 5 & 6: CAPACITY TIER AND FINAL DECISION LOGIC
        let capacityTier = "-";
        let status = "";
        let reason = "";

        if (knockoutFailures.length > 0) {
          // If they failed knockouts, auto-reject
          status = "Auto-Reject";
          // SUPER UPGRADE: Print the exact rule they failed so you don't have to guess!
          reason = knockoutFailures[0];
        } else {
          // Only calculate capacity tier if they passed the knockouts
          if (dti < 35) capacityTier = "Prime Approval";
          else if (dti <= 45) capacityTier = "Standard Approval";
          else if (dti <= 50) capacityTier = "Borderline Approval";
          else capacityTier = "Extreme Risk";

          if (dti > 50) {
            status = "Reject / Manual Review";
            reason = "DTI exceeds 50% capacity limit";
            capacityTier = "-";
          } else {
            status = "Approved";
            reason = capacityTier;
          }
        }

        // STEP 7: UPDATE UI DASHBOARD (Safely)
        if (scoreValue) scoreValue.textContent = finalCreditScore;
        if (interestRateValue) interestRateValue.textContent = `${assignedInterestRate}%`;
        if (proposedEmiValue) proposedEmiValue.textContent = `₹${proposedEmi.toFixed(2)}`;
        if (totalMonthlyDebtValue) totalMonthlyDebtValue.textContent = `₹${totalMonthlyObligations.toFixed(2)}`;
        if (dtiValue) dtiValue.textContent = `${dti.toFixed(1)}%`;
        if (capacityTierValue) capacityTierValue.textContent = capacityTier; // Will be "-" if rejected

        if (finalDecision) {
          finalDecision.textContent = status;
          finalDecision.style.color = status === "Approved" ? "#166534" : "#b91c1c";
        }

        if (knockoutList) {
          knockoutList.innerHTML = "";
          if (knockoutFailures.length === 0) {
            knockoutList.innerHTML = "<li>✅ Passed all knockout rules</li>";
          } else {
            knockoutFailures.forEach(fail => {
              const li = document.createElement("li");
              li.textContent = `❌ ${fail}`;
              knockoutList.appendChild(li);
            });
          }
        }

        if (reasonList) {
          reasonList.innerHTML = `<li>${reason}</li>`;
        }

        // Scroll smoothly to results
        const outputSection = document.getElementById("output");
        if (outputSection) outputSection.scrollIntoView({ behavior: 'smooth' });

      } catch (error) {
        console.error("The script crashed during calculation:", error);
      }
    });
  }

  // Visual Effects (Ripple)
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

  document.querySelectorAll(".ripple-button").forEach(attachRipple);

  // Theme Toggling (Dark/Light Mode)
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
});