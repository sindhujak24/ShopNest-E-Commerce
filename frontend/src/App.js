import { BrowserRouter } from "react-router-dom";
import { AuthProvider } from "./context/AuthContext";
import { CartProvider } from "./context/CartContext";
import Navbar from "./components/Navbar";
import AppRoutes from "./routes/AppRoutes";

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <CartProvider>
          <Navbar />
          <main id="main-content" tabIndex={-1}><AppRoutes /></main>
        </CartProvider>
      </AuthProvider>
    </BrowserRouter>
  );
}

export default App;
