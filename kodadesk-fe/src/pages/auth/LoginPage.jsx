import { useState } from "react";
import { Eye, EyeOff } from "lucide-react";
import { Card } from "@/components/ui/card";
import { FormField } from "@/components/shared/FormField";
import { AppButton } from "@/components/shared/AppButton";
import { StatusBanner } from "@/components/shared/StatusBanner";
import { useNavigate } from "react-router";
// import { StatusBanner } from "@/components/common/StatusBanner";

export function LoginPage({ onLoginSuccess, initialError = "" }) {
  const [form, setForm] = useState({ username: "", password: "" });
  const [showPassword, setShowPassword] = useState(false);
  const [errors, setErrors] = useState({});
  const [apiError, setApiError] = useState(initialError);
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
    if (!form.username.trim()) nextErrors.username = "Username is required.";
    if (!form.password) nextErrors.password = "Password is required.";

    if (Object.keys(nextErrors).length > 0) {
      setErrors(nextErrors);
      return;
    }

    setIsLoading(true);
    setApiError("");

    try {
      // TODO: Ganti dengan panggilan API Login DTO kamu
      await new Promise((resolve) => setTimeout(resolve, 600));
      onLoginSuccess?.(form);
    } catch (err) {
      // Pertahankan input ketika gagal sesuai foundation rules
      setApiError(
        err?.message ||
          "Unable to sign in. Check your credentials and try again.",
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
          Secure Sign-In
        </p>
        <h2 className="text-page-heading text-text-primary">
          Sign in to KodaDesk
        </h2>
        <p className="text-body text-text-secondary">
          Use your company credentials to access your workspace.
        </p>
      </div>

      <form onSubmit={handleSubmit} className="flex flex-col gap-5" noValidate>
        <FormField
          id="username"
          label="Username"
          type="text"
          placeholder="Enter your username"
          value={form.username}
          onChange={handleChange("username")}
          error={errors.username}
          autoComplete="username"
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
              autoComplete="current-password"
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

        {/* Banner error dari API (posisi di antara Password & Sign In sesuai auth1.png) */}
        {apiError && (
          <StatusBanner variant="error" className="flex w-full">
            {apiError}
          </StatusBanner>
        )}

        <AppButton
          type="submit"
          variant="primary"
          isLoading={isLoading}
          className="w-full"
        >
          Sign In
        </AppButton>

        <div className="pt-1">
          <AppButton
            type="button"
            variant="ghost"
            onClick={() => navigate("/register")}
            className="min-h-0 px-0 py-1 hover:bg-transparent hover:underline"
          >
            Register (Development)
          </AppButton>
        </div>
      </form>
    </Card>
  );
}
