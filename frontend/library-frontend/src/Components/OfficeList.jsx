import { useState, useEffect } from "react";
import axios from "axios";
import LibraryButton from "./LibraryButton";

const API = "http://localhost:8081/api/offices";

function OfficeList({ refreshKey }) {
  const [offices, setOffices] = useState([]);
  const [search, setSearch] = useState("");

  async function loadOffices() {
    try {
      const response = await axios.get(`${API}/all`);
      setOffices(response.data);
    } catch (error) {
      console.error(error);
      alert("Could not load offices - is Spring Boot running on port 8081?");
    }
  }

  useEffect(() => {
    loadOffices();
  }, [refreshKey]);

  const text = search.trim().toLowerCase();
  const filteredOffices = offices.filter(
    (office) =>
      (office.name || "").toLowerCase().includes(text) ||
      (office.roomNumber || "").toLowerCase().includes(text)
  );

  async function deleteOffice(id) {
    if (!window.confirm("Are you sure you want to delete this office?")) return;
    try {
      const response = await axios.delete(`${API}/delete/${id}`);
      alert(response.data);
      setOffices(offices.filter((office) => office.id !== id));
    } catch (error) {
      console.error(error);
      alert(error.response?.data || "Office is not deleted");
    }
  }

  function updateOffice() {
    alert("Update is not available yet");
  }

  return (
    <section style={{ border: "3px solid teal", padding: "16px", margin: "16px 0" }}>
      <h2>AVAILABLE OFFICES</h2>

      <input
        type="text"
        placeholder="Search by office name or office number"
        value={search}
        onChange={(e) => setSearch(e.target.value)}
        style={{ width: "320px" }}
      />

      {filteredOffices.length > 0 ? (
        <table border="1" style={{ margin: "16px auto", borderCollapse: "collapse" }}>
          <thead>
            <tr>
              <th>#</th>
              <th>Office Name</th>
              <th>Office Number</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            {filteredOffices.map((office, index) => (
              <tr key={office.id}>
                <td>{index + 1}</td>
                <td>{office.name || "-"}</td>
                <td>{office.roomNumber}</td>
                <td>
                  <LibraryButton buttonLabel="Update" buttonAction={updateOffice} />
                  <LibraryButton
                    buttonLabel="Delete"
                    buttonAction={() => deleteOffice(office.id)}
                  />
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      ) : (
        <p>{offices.length === 0 ? "No offices saved yet." : "No office matches your search."}</p>
      )}

      <p>
        Showing {filteredOffices.length} of {offices.length} offices
      </p>
    </section>
  );
}

export default OfficeList;
