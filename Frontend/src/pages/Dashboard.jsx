import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../services/api";
import Navbar from "../components/Navbar";

const Dashboard = () => {
    const navigate = useNavigate();

    const [projects, setProjects] = useState([]);
    const [loading, setLoading] = useState(true);

    const [showCreateForm, setShowCreateForm] = useState(false);
    const [name, setName] = useState("");
    const [description, setDescription] = useState("");
    const [creating, setCreating] = useState(false);
    const [error, setError] = useState("");

    const [showCreateUserForm, setShowCreateUserForm] = useState(false);
    const [userName, setUserName] = useState("");
    const [userEmail, setUserEmail] = useState("");
    const [userPassword, setUserPassword] = useState("");
    const [userRole, setUserRole] = useState("DEVELOPER");
    const [creatingUser, setCreatingUser] = useState(false);
    const [userError, setUserError] = useState("");

    const user = JSON.parse(localStorage.getItem("user"));
    const role = user?.role;

    const canCreateProject =
        role === "ADMIN" || role === "MANAGER";

    useEffect(() => {
        const fetchProjects = async () => {
            try {
                const response = await api.get("/projects");
                setProjects(response.data);
            } catch (error) {
                console.error("Failed to fetch projects:", error);
            } finally {
                setLoading(false);
            }
        };

        fetchProjects();
    }, []);

    const handleCreateProject = async (e) => {
        e.preventDefault();

        setError("");

        if (!name.trim()) {
            setError("Project name is required");
            return;
        }

        try {
            setCreating(true);

            const response = await api.post("/projects", {
                name,
                description,
            });

            setProjects((prev) => [...prev, response.data]);

            setName("");
            setDescription("");
            setShowCreateForm(false);
        } catch (error) {
            console.error("Failed to create project:", error);

            if (error.response?.status === 403) {
                setError("You are not allowed to create projects.");
            } else {
                setError(
                    error.response?.data?.message ||
                    "Failed to create project."
                );
            }
        } finally {
            setCreating(false);
        }
    };

    return (
        <div className="min-h-screen bg-gray-100">
            <Navbar />

            <div className="p-8">

                <div className="flex items-center justify-between mb-8">
                    <div>
                        <h1 className="text-3xl font-bold text-gray-900">
                            WorkFlow Dashboard
                        </h1>

                        <p className="text-gray-500 mt-2">
                            Your projects
                        </p>
                    </div>

                    <div className="flex gap-3">
                        {role === "ADMIN" && (
                            <button
                                onClick={() => {
                                    setShowCreateUserForm(true);
                                    setUserError("");
                                }}
                                className="bg-green-600 text-white px-5 py-2.5 rounded-lg hover:bg-green-700 transition"
                            >
                                + Create User
                            </button>
                        )}

                        {canCreateProject && (
                            <button
                                onClick={() => {
                                    setShowCreateForm(true);
                                    setError("");
                                }}
                                className="bg-blue-600 text-white px-5 py-2.5 rounded-lg hover:bg-blue-700 transition"
                            >
                                + Create Project
                            </button>
                        )}
                    </div>
                </div>

                {showCreateForm && (
                    <div className="bg-white p-6 rounded-xl shadow mb-8 max-w-xl">
                        <h2 className="text-xl font-semibold mb-4">
                            Create Project
                        </h2>

                        <form onSubmit={handleCreateProject}>

                            <label className="block text-sm font-medium text-gray-700 mb-2">
                                Project Name
                            </label>

                            <input
                                type="text"
                                value={name}
                                onChange={(e) => setName(e.target.value)}
                                placeholder="Enter project name"
                                className="w-full border border-gray-300 rounded-lg px-4 py-2 mb-4 focus:outline-none focus:ring-2 focus:ring-blue-500"
                            />

                            <label className="block text-sm font-medium text-gray-700 mb-2">
                                Description
                            </label>

                            <textarea
                                value={description}
                                onChange={(e) =>
                                    setDescription(e.target.value)
                                }
                                placeholder="Enter project description"
                                rows="4"
                                className="w-full border border-gray-300 rounded-lg px-4 py-2 mb-4 focus:outline-none focus:ring-2 focus:ring-blue-500"
                            />

                            {error && (
                                <p className="text-red-500 text-sm mb-4">
                                    {error}
                                </p>
                            )}

                            <div className="flex gap-3">

                                <button
                                    type="submit"
                                    disabled={creating}
                                    className="bg-blue-600 text-white px-5 py-2 rounded-lg hover:bg-blue-700 transition disabled:opacity-50"
                                >
                                    {creating
                                        ? "Creating..."
                                        : "Create Project"}
                                </button>

                                <button
                                    type="button"
                                    onClick={() => {
                                        setShowCreateForm(false);
                                        setError("");
                                    }}
                                    className="bg-gray-200 text-gray-700 px-5 py-2 rounded-lg hover:bg-gray-300 transition"
                                >
                                    Cancel
                                </button>

                            </div>
                        </form>
                    </div>
                )}

                {showCreateUserForm && role === "ADMIN" && (
                    <div className="bg-white p-6 rounded-xl shadow mb-8 max-w-xl">
                        <h2 className="text-xl font-semibold mb-4">
                            Create User
                        </h2>

                        <form
                            onSubmit={async (e) => {
                                e.preventDefault();
                                setUserError("");

                                try {
                                    setCreatingUser(true);

                                    await api.post("/users", {
                                        name: userName,
                                        email: userEmail,
                                        password: userPassword,
                                        role: userRole,
                                    });

                                    setUserName("");
                                    setUserEmail("");
                                    setUserPassword("");
                                    setUserRole("DEVELOPER");
                                    setShowCreateUserForm(false);
                                } catch (error) {
                                    console.error("Failed to create user:", error);

                                    if (error.response?.status === 403) {
                                        setUserError(
                                            "Only admins can create users."
                                        );
                                    } else {
                                        setUserError(
                                            error.response?.data?.message ||
                                            "Failed to create user."
                                        );
                                    }
                                } finally {
                                    setCreatingUser(false);
                                }
                            }}
                        >
                            <label className="block text-sm font-medium text-gray-700 mb-2">
                                Name
                            </label>

                            <input
                                type="text"
                                value={userName}
                                onChange={(e) => setUserName(e.target.value)}
                                placeholder="Enter name"
                                className="w-full border border-gray-300 rounded-lg px-4 py-2 mb-4"
                                required
                            />

                            <label className="block text-sm font-medium text-gray-700 mb-2">
                                Email
                            </label>

                            <input
                                type="email"
                                value={userEmail}
                                onChange={(e) => setUserEmail(e.target.value)}
                                placeholder="Enter email"
                                className="w-full border border-gray-300 rounded-lg px-4 py-2 mb-4"
                                required
                            />

                            <label className="block text-sm font-medium text-gray-700 mb-2">
                                Password
                            </label>

                            <input
                                type="password"
                                value={userPassword}
                                onChange={(e) => setUserPassword(e.target.value)}
                                placeholder="Enter password"
                                className="w-full border border-gray-300 rounded-lg px-4 py-2 mb-4"
                                required
                            />

                            <label className="block text-sm font-medium text-gray-700 mb-2">
                                Role
                            </label>

                            <select
                                value={userRole}
                                onChange={(e) => setUserRole(e.target.value)}
                                className="w-full border border-gray-300 rounded-lg px-4 py-2 mb-4"
                            >
                                <option value="DEVELOPER">Developer</option>
                                <option value="MANAGER">Manager</option>
                                <option value="ADMIN">Admin</option>
                            </select>

                            {userError && (
                                <p className="text-red-500 text-sm mb-4">
                                    {userError}
                                </p>
                            )}

                            <div className="flex gap-3">
                                <button
                                    type="submit"
                                    disabled={creatingUser}
                                    className="bg-green-600 text-white px-5 py-2 rounded-lg hover:bg-green-700 transition disabled:opacity-50"
                                >
                                    {creatingUser ? "Creating..." : "Create User"}
                                </button>

                                <button
                                    type="button"
                                    onClick={() => {
                                        setShowCreateUserForm(false);
                                        setUserError("");
                                    }}
                                    className="bg-gray-200 text-gray-700 px-5 py-2 rounded-lg hover:bg-gray-300 transition"
                                >
                                    Cancel
                                </button>
                            </div>
                        </form>
                    </div>
                )}

                {loading ? (
                    <p className="text-gray-500">
                        Loading projects...
                    </p>
                ) : projects.length === 0 ? (
                    <p className="text-gray-500">
                        No projects found.
                    </p>
                ) : (
                    <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">

                        {projects.map((project) => (
                            <div
                                key={project.id}
                                className="bg-white p-6 rounded-xl shadow"
                            >
                                <h2 className="text-xl font-semibold">
                                    {project.name}
                                </h2>

                                <p className="text-gray-500 mt-2">
                                    {project.description}
                                </p>

                                <p className="text-sm text-gray-400 mt-4">
                                    Owner: {project.ownerName}
                                </p>

                                <p className="text-sm text-gray-500 mt-2">
                                    Issues: {project.issueCount}
                                </p>

                                <button
                                    onClick={() =>
                                        navigate(
                                            `/dashboard/projects/${project.id}`
                                        )
                                    }
                                    className="mt-5 w-full bg-blue-600 text-white py-2 rounded-lg hover:bg-blue-700 transition"
                                >
                                    View Project
                                </button>
                            </div>
                        ))}

                    </div>
                )}
            </div>
        </div>
    );
};

export default Dashboard;