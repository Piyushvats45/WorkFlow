import { useState, useEffect } from "react";
import { useParams, useNavigate } from "react-router-dom";
import api from "../services/api";

const CreateIssue = () => {
    const { projectId } = useParams();
    const navigate = useNavigate();

    const [title, setTitle] = useState("");
    const [description, setDescription] = useState("");
    const [status, setStatus] = useState("TODO");
    const [priority, setPriority] = useState("MEDIUM");

    const [users, setUsers] = useState([]);
    const [assigneeId, setAssigneeId] = useState("");

    const [error, setError] = useState("");
    useEffect(() => {
        const fetchUsers = async () => {
            try {
                const response = await api.get("/users");
                setUsers(response.data);
            } catch (error) {
                console.error("Failed to fetch users:", error);
            }
        };

        fetchUsers();
    }, []);

    const handleCreateIssue = async () => {
        setError("");
        try {
            const response = await api.post("/issues", {
                title: title,
                description: description,
                status: status,
                priority: priority,
                projectId: Number(projectId),
                assigneeId: assigneeId ? Number(assigneeId) : null,
            });

            console.log("Issue created:", response.data);

            navigate(`/dashboard/projects/${projectId}`);
        } catch (error) {
            console.error("Failed to create issue:", error);

            if (error.response?.status === 403) {
                setError("You are not allowed to create issues in this project.");
            } else {
                setError(
                    error.response?.data?.message ||
                    "Failed to create issue."
                );
            }
        }
    };

    return (
        <div className="min-h-screen bg-gray-100 p-8">
            <button
                onClick={() => navigate(-1)}
                className="mb-6 text-blue-600 hover:text-blue-800 font-medium"
            >
                ← Back to Project
            </button>

            <div className="max-w-3xl mx-auto bg-white p-8 rounded-xl shadow">
                <h1 className="text-3xl font-bold text-gray-900">
                    Create Issue
                </h1>

                <p className="text-gray-500 mt-2">
                    Create a new issue for this project.
                </p>

                <p className="text-sm text-gray-400 mt-4">
                    Project ID: {projectId}
                </p>

                <div className="mt-8">
                    <label className="block text-sm font-medium text-gray-700 mb-2">
                        Issue Title
                    </label>

                    <input
                        type="text"
                        placeholder="Enter issue title"
                        value={title}
                        onChange={(e) => setTitle(e.target.value)}
                        className="w-full border border-gray-300 rounded-lg px-4 py-3 focus:outline-none focus:ring-2 focus:ring-blue-500"
                    />
                </div>

                <div className="mt-6">
                    <label className="block text-sm font-medium text-gray-700 mb-2">
                        Description
                    </label>

                    <textarea
                        value={description}
                        onChange={(e) => setDescription(e.target.value)}
                        placeholder="Describe the issue..."
                        rows="5"
                        className="w-full border border-gray-300 rounded-lg px-4 py-3 focus:outline-none focus:ring-2 focus:ring-blue-500"
                    />
                </div>

                <div className="mt-6">
                    <label className="block text-sm font-medium text-gray-700 mb-2">
                        Status
                    </label>

                    <select
                        value={status}
                        onChange={(e) => setStatus(e.target.value)}
                        className="w-full border border-gray-300 rounded-lg px-4 py-3 focus:outline-none focus:ring-2 focus:ring-blue-500"
                    >
                        <option value="TODO">TODO</option>
                        <option value="IN_PROGRESS">IN_PROGRESS</option>
                        <option value="IN_REVIEW">IN_REVIEW</option>
                        <option value="TESTING">TESTING</option>
                        <option value="DONE">DONE</option>
                    </select>
                </div>

                <div className="mt-6">
                    <label className="block text-sm font-medium text-gray-700 mb-2">
                        Priority
                    </label>

                    <select
                        value={priority}
                        onChange={(e) => setPriority(e.target.value)}
                        className="w-full border border-gray-300 rounded-lg px-4 py-3 focus:outline-none focus:ring-2 focus:ring-blue-500"
                    >
                        <option value="LOW">LOW</option>
                        <option value="MEDIUM">MEDIUM</option>
                        <option value="HIGH">HIGH</option>
                        <option value="CRITICAL">CRITICAL</option>
                    </select>
                </div>

                <div className="mt-6">
                    <label className="block text-sm font-medium text-gray-700 mb-2">
                        Assignee
                    </label>

                    <select
                        value={assigneeId}
                        onChange={(e) => setAssigneeId(e.target.value)}
                        className="w-full border border-gray-300 rounded-lg px-4 py-3 focus:outline-none focus:ring-2 focus:ring-blue-500"
                    >
                        <option value="">Unassigned</option>

                        {users.map((user) => (
                            <option key={user.id} value={user.id}>
                                {user.name}
                            </option>
                        ))}
                    </select>
                </div>
                {error && (
                    <div className="mt-6 bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg">
                        {error}
                    </div>
                )}

                <button
                    onClick={handleCreateIssue}
                    className="mt-8 w-full bg-blue-600 text-white py-3 rounded-lg font-medium hover:bg-blue-700 transition"
                >
                    Create Issue
                </button>
            </div>
        </div >
    );
}

export default CreateIssue
