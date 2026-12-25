import { useState } from "react";
import { Eye, EyeOff } from "lucide-react";
import { Card } from "@/components/ui/card";
import { FormField } from "@/components/shared/FormField";
import { AppButton } from "@/components/shared/AppButton";
import { StatusBanner } from "@/components/shared/StatusBanner";
import { useNavigate } from "react-router";

export function RegisterPage({ onRegisterSuccess }) {
  const [form, setForm] = useState({
    fullName: "",
    employeeNumber: "",
    username: "",
    email: "",
    password: "",
    confirmPassword: "",
  });
  const [showPassword, setShowPassword] = useState(false);
  const [errors, setErrors] = useState({});
  const [apiError, setApiError] = useState("");
  const [isLoading, setIsLoading] = useState(false);
  const navigate = useNavigate();

  const handleChange = (field) => (e) => {
    setForm((prev) => ({ ...prev, [field]: e.target.value }));
    if (errors[field]) {
      setErrors((prev) => ({ ...prev, [field]: "" }));
    }
    if (apiError) setApiError("");
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    const nextErrors = {};
    if (!form.fullName.trim()) nextErrors.fullName = "Full name is required.";
    if (!form.employeeNumber.trim()) {
      nextErrors.employeeNumber = "Employee number is required.";
    }
    if (!form.username.trim()) nextErrors.username = "Username is required.";
    if (!form.email.trim()) {
      nextErrors.email = "Email is required.";
    } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)) {
      nextErrors.email = "Enter a valid email address.";
    }
    if (!form.password) nextErrors.password = "Password is required.";
    if (!form.confirmPassword) {
      nextErrors.confirmPassword = "Confirm password is required.";
    } else if (form.password !== form.confirmPassword) {
      nextErrors.confirmPassword = "Passwords do not match.";
    }

    if (Object.keys(nextErrors).length > 0) {
      setErrors(nextErrors);
      return;
    }

    setIsLoading(true);
    setApiError("");

    try {
      // TODO: Ganti dengan panggilan API register development kamu
      await new Promise((resolve) => setTimeout(resolve, 600));
      onRegisterSuccess?.(form);
    } catch (err) {
      // Pertahankan input ketika gagal
      setApiError(
        err?.message || "Unable to create account. Please try again.",
      );
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <Card className="w-full max-w-[440px] rounded-surface border border-border bg-surface p-8 shadow-none">
      {/* Header Form */}
      <div className="mb-6 flex flex-col gap-1.5">
        <p className="text-[11px] font-semibold tracking-wider text-primary uppercase">
          Development Registration
        </p>
        <h2 className="text-page-heading text-text-primary">
          Create an account
        </h2>
        <p className="text-body text-text-secondary">
          Development registration creates a Requester account.
        </p>
      </div>

      <form onSubmit={handleSubmit} className="flex flex-col gap-4" noValidate>
        <FormField
          id="fullName"
          label="Full name"
          type="text"
          placeholder="Enter your full name"
          value={form.fullName}
          onChange={handleChange("fullName")}
          error={errors.fullName}
          autoComplete="name"
          required
        />

        <FormField
          id="employeeNumber"
          label="Employee number"
          type="text"
          placeholder="Enter your employee number"
          value={form.employeeNumber}
          onChange={handleChange("employeeNumber")}
          error={errors.employeeNumber}
          required
        />

        <FormField
          id="username"
          label="Username"
          type="text"
          placeholder="Choose a username"
          value={form.username}
          onChange={handleChange("username")}
          error={errors.username}
          autoComplete="username"
          required
        />

        <FormField
          id="email"
          label="Email"
          type="email"
          placeholder="name@company.com"
          value={form.email}
          onChange={handleChange("email")}
          error={errors.email}
          autoComplete="email"
          required
        />

        {/* Password dengan tombol Show/Hide di kanan */}
        <div className="flex items-start gap-3">
          <div className="min-w-0 flex-1">
            <FormField
              id="password"
              label="Password"
              type={showPassword ? "text" : "password"}
              placeholder="Enter your password"
              value={form.password}
              onChange={handleChange("password")}
              error={errors.password}
              autoComplete="new-password"
              required
            />
          </div>

          <AppButton
            type="button"
            variant="ghost"
            onClick={() => setShowPassword((prev) => !prev)}
            className="mt-[22px] shrink-0 px-2 hover:bg-transparent"
            aria-label={showPassword ? "Hide password" : "Show password"}
          >
            {showPassword ? (
              <EyeOff className="h-4 w-4" aria-hidden="true" />
            ) : (
              <Eye className="h-4 w-4" aria-hidden="true" />
            )}
            <span>{showPassword ? "Hide" : "Show"}</span>
          </AppButton>
        </div>

        <FormField
          id="confirmPassword"
          label="Confirm password"
          type={showPassword ? "text" : "password"}
          placeholder="Re-enter your password"
          value={form.confirmPassword}
          onChange={handleChange("confirmPassword")}
          error={errors.confirmPassword}
          autoComplete="new-password"
          required
        />

        {apiError && (
          <StatusBanner variant="error" className="flex w-full">
            {apiError}
          </StatusBanner>
        )}

        <AppButton
          type="submit"
          variant="primary"
          isLoading={isLoading}
          className="mt-1 w-full"
        >
          Create Account
        </AppButton>

        <div className="pt-1">
          <AppButton
            type="button"
            variant="ghost"
            onClick={() => navigate("/login")}
            className="min-h-0 px-0 py-1 hover:bg-transparent hover:underline"
          >
            Back to Sign In
          </AppButton>
        </div>
      </form>
    </Card>
  );
}
