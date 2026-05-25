from dataclasses import dataclass

@dataclass
class LoanApplication:
    # Income & Debts
    monthly_income: float
    existing_emis: float
    # New Loan Details
    loan_amount: float
    interest_rate_annual: float
    tenure_months: int
    # Risk Profile
    credit_score: int
    recent_defaults: int
    past_settlements: bool
    current_employer_tenure_months: int
    bounced_payments_6m: int

class BankUnderwritingEngine:
    def __init__(self, application: LoanApplication):
        self.app = application
        self.proposed_emi = self._calculate_emi()
        self.total_monthly_obligations = self.proposed_emi + self.app.existing_emis
        self.dti = self._calculate_dti()

    def _calculate_emi(self) -> float:
        """Calculates standard amortization EMI: P * r * (1+r)^n / ((1+r)^n - 1)"""
        P = self.app.loan_amount
        r = (self.app.interest_rate_annual / 12) / 100  # Monthly interest rate
        n = self.app.tenure_months
        
        if r == 0:
            return P / n
            
        emi = P * r * ((1 + r)**n) / (((1 + r)**n) - 1)
        return round(emi, 2)

    def _calculate_dti(self) -> float:
        """Calculates FOIR / DTI"""
        if self.app.monthly_income <= 0:
            return 100.0
        return (self.total_monthly_obligations / self.app.monthly_income) * 100

    def calculate_income_targets(self) -> dict:
        """Calculates the Minimum and Ideal income required for this specific loan setup."""
        return {
            "minimum_required_income": round(self.total_monthly_obligations / 0.50, 2),
            "ideal_required_income": round(self.total_monthly_obligations / 0.35, 2)
        }

    def run_knockout_rules(self) -> list:
        """Phase 1: Hard Boundaries. Returns a list of failure reasons (empty if passed)."""
        failures = []
        if self.app.recent_defaults > 0:
            failures.append("Recent defaults > 0 in last 12-24 months")
        if self.app.past_settlements:
            failures.append("Past loans marked as Settled/Written-off")
        if self.app.credit_score < 650:
            failures.append(f"Credit Score ({self.app.credit_score}) is below 650")
        if self.app.monthly_income < 15000:
            failures.append("Monthly income is below ₹15,000 threshold")
        if self.app.current_employer_tenure_months < 6:
            failures.append("Job stability is under 6 months")
        if self.app.bounced_payments_6m > 1:
            failures.append("More than 1 bounced payment in last 6 months")
        
        return failures

    def evaluate_capacity(self) -> str:
        """Phase 2: DTI / FOIR Assessment"""
        if self.dti < 35:
            return "Prime Approval (Best Interest Rates)"
        elif 35 <= self.dti <= 45:
            return "Standard Approval"
        elif 45 < self.dti <= 50:
            return "Borderline Approval (Higher Interest)"
        else:
            return "Extreme Risk - Reject (Unless strong compensating factors exist)"

    def generate_decision_report(self) -> dict:
        """Orchestrates the rules and returns a full JSON-ready assessment."""
        knockout_failures = self.run_knockout_rules()
        capacity_decision = self.evaluate_capacity()
        income_targets = self.calculate_income_targets()

        # Final Decision Logic
        if knockout_failures:
            final_status = "Auto-Reject"
            reason = "Failed Knock-out Phase"
        elif self.dti > 50:
            final_status = "Reject / Manual Review"
            reason = "DTI exceeds 50% capacity limit"
        else:
            final_status = "Approved"
            reason = capacity_decision

        return {
            "application_status": final_status,
            "status_reason": reason,
            "financial_metrics": {
                "calculated_proposed_emi": self.proposed_emi,
                "total_monthly_debt": self.total_monthly_obligations,
                "calculated_dti_percentage": round(self.dti, 2)
            },
            "income_analysis": income_targets,
            "knockout_phase": {
                "passed": len(knockout_failures) == 0,
                "failure_reasons": knockout_failures
            },
            "capacity_phase": {
                "tier": capacity_decision
            }
        }

# ==========================================
# Example Usage (For Testing in Terminal)
# ==========================================
if __name__ == "__main__":
    # Test Case: The "5L Loan" example you provided
    test_app = LoanApplication(
        monthly_income=50000,
        existing_emis=0,
        loan_amount=500000,
        interest_rate_annual=12.0,
        tenure_months=36, # 3 years
        credit_score=720,
        recent_defaults=0,
        past_settlements=False,
        current_employer_tenure_months=14,
        bounced_payments_6m=0
    )

    engine = BankUnderwritingEngine(test_app)
    report = engine.generate_decision_report()
    engine.plot_acceptance_criteria()   
    
    import json
    print(json.dumps(report, indent=4))