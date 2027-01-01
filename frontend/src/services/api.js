const API_BASE_URL = "http://localhost:8080/api";

export async function apiRequest(endpoint, options = {}) {
    const token = localStorage.getItem("team_os_token");

    const response = await fetch(`${API_BASE_URL}${endpoint}`, {
        ...options,
        headers: {
            "Content-Type": "application/json",
            ...(token ? { Authorization: `Bearer ${token}` } : {}),
            ...options.headers,
        },
    });

    const data = await response.json().catch(() => null);

    if (!response.ok) {
        throw new Error(
            data?.message || `Request failed: ${response.status}`
        );
    }

    return data;
}

export const registerUser = async (userData) => {
    return apiRequest("/auth/register", {
        method: "POST",
        body: JSON.stringify(userData),
    });
};

export const loginUser = async (credentials) => {
    return apiRequest("/auth/login", {
        method: "POST",
        body: JSON.stringify(credentials),
    });
};

// Get logged-in user's workspaces
export const getMyWorkspaces = async () => {
    return apiRequest("/workspaces/my", {
        method: "GET",
    });
};

export const createWorkspace = async (workspaceData) => {
    return apiRequest("/workspaces", {
        method: "POST",
        body: JSON.stringify(workspaceData),
    });
};

// Get all tasks of a workspace
export const getWorkspaceTasks = async (workspaceId) => {
    return apiRequest(`/workspaces/${workspaceId}/tasks`, {
        method: "GET",
    });
};

// Get workspace members
export const getWorkspaceMembers = async (workspaceId) => {
    return apiRequest(`/workspaces/${workspaceId}/members`, {
        method: "GET",
    });
};

// Get workspace activities
export const getWorkspaceActivities = async (workspaceId) => {
    return apiRequest(`/workspaces/${workspaceId}/activities`, {
        method: "GET",
    });
};