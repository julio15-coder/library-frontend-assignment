import { NavLink } from "react-router-dom"

const menuItems = [
  { label: "Dashboard", path: "/main" },
  { label: "Offices", path: "/offices" },
  { label: "Logout", path: "/" },
]

function LibraryHeader({ title = "Library Management System" }) {
  return (
    <header style={{ padding: "12px 0", borderBottom: "2px solid indigo" }}>
      <h1 style={{ fontSize: "28px", margin: "0 0 8px" }}>
        {title.toUpperCase()}
      </h1>

      <nav style={{ display: "flex", justifyContent: "center", gap: "20px" }}>
        {menuItems.map((item) => (
          <NavLink
            key={item.path}
            to={item.path}
            end
            style={({ isActive }) => ({
              fontWeight: isActive ? "bold" : "normal",
              textDecoration: isActive ? "underline" : "none",
              color: "indigo",
            })}
          >
            {item.label}
          </NavLink>
        ))}
      </nav>
    </header>
  )
}


export default LibraryHeader