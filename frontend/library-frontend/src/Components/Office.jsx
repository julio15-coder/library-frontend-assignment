import { useState } from "react";
import axios from "axios";
import LibraryButton from "./LibraryButton";

const API = "http://localhost:8081/api/offices";

function Office({ onSaved }) {
  const [name, setName] = useState("");
  const [roomNumber, setRoomNumber] = useState("");

  async function saveOffice() {
    if (roomNumber.trim() === "") {
      alert("Please enter a room number");
      return;
    }
    try {
      const response = await axios.post(`${API}/save`, {
        name: name,
        roomNumber: roomNumber,
      });
      alert(response.data);
      setName("");
      setRoomNumber("");
      if (onSaved) onSaved();
    } catch (error) {
      console.error(error);
      alert(error.response?.data || "Office is not saved - is Spring Boot running?");
    }
  }

  return (
    <section style={{ border: "3px solid teal", padding: "16px", margin: "16px 0" }}>
      <h2>SAVE OFFICE</h2>

      <label htmlFor="officeName">Office Name: </label>
      <input
        id="officeName"
        type="text"
        placeholder="e.g. Cardiology"
        value={name}
        onChange={(e) => setName(e.target.value)}
      />
      <br />

      <label htmlFor="roomNumber">Room Number: </label>
      <input
        id="roomNumber"
        type="text"
        placeholder="e.g. R101"
        value={roomNumber}
        onChange={(e) => setRoomNumber(e.target.value)}
      />
      <br />

      <LibraryButton buttonLabel="Save" buttonAction={saveOffice} />
    </section>
  );
}

export default Office;