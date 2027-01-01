
import { useState } from "react";
import { loginUser, registerUser } from "../services/api";
import "./Auth.css";

export default function Auth({ onLogin }) {
    const [isLogin, setIsLogin] = useState(true);
    const [fullName, setFullName] = useState("");
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const [message, setMessage] = useState("");

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError("");
        setMessage("");

        if (!isLogin && fullName.trim().length === 0) {
            setError("Please enter your full name.");
            return;
        }

        setLoading(true);

        try {
            if (isLogin) {
                const data = await loginUser({ email, password });

                if (!data.token) {
                    throw new Error("Login response did not contain a token.");
                }

                onLogin(data.token);
            } else {
                await registerUser({ fullName, email, password });
                setMessage("Account created successfully. Please sign in.");
                setIsLogin(true);
                setPassword("");
            }
        } catch (err) {
            setError(err.message || "Something went wrong.");
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="auth-page">
            <div className="auth-card">
                <div className="auth-brand">
                    <div className="auth-logo">A</div>
                    <span>AI-TeamOS</span>
                </div>

                <div className="auth-heading">
                    <p className="auth-eyebrow">TEAM PRODUCTIVITY PLATFORM</p>
                    <h1>{isLogin ? "Welcome back." : "Create account."}</h1>
                    <p>
                        {isLogin
                            ? "Sign in to continue to your workspace."
                            : "Start managing your team's work in one place."}
                    </p>
                </div>

                <div className="auth-tabs">
                    <button
                        type="button"
                        className={isLogin ? "active" : ""}
                        onClick={() => {
                            setIsLogin(true);
                            setError("");
                            setMessage("");
                        }}
                    >
                        Sign In
                    </button>

                    <button
                        type="button"
                        className={!isLogin ? "active" : ""}
                        onClick={() => {
                            setIsLogin(false);
                            setError("");
                            setMessage("");
                        }}
                    >
                        Sign Up
                    </button>
                </div>

                <form onSubmit={handleSubmit}>
                    {!isLogin && (
                        <div className="auth-field">
                            <label>Full Name</label>
                            <input
                                type="text"
                                placeholder="Enter your full name"
                                value={fullName}
                                onChange={(e) => setFullName(e.target.value)}
                                required
                            />
                        </div>
                    )}

                    <div className="auth-field">
                        <label>Email Address</label>
                        <input
                            type="email"
                            placeholder="you@example.com"
                            value={email}
                            onChange={(e) => setEmail(e.target.value)}
                            required
                        />
                    </div>

                    <div className="auth-field">
                        <label>Password</label>
                        <input
                            type="password"
                            placeholder="Enter your password"
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                            minLength={isLogin ? undefined : 8}
                            required
                        />
                    </div>

                    {error && <p className="auth-error">{error}</p>}
                    {message && <p className="auth-success">{message}</p>}

                    <button
                        className="auth-submit"
                        type="submit"
                        disabled={loading}
                    >
                        {loading
                            ? "Please wait..."
                            : isLogin
                                ? "Sign In →"
                                : "Create Account →"}
                    </button>
                </form>

                <p className="auth-footer">
                    Secure workspace access powered by JWT authentication.
                </p>
            </div>
        </div>
    );
}
