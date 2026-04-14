# 🍕 FoodExpress - User Guide

## 🌐 Access the Application

**Open the application:**
```bash
open /Users/abbhatia/Desktop/deepshi/food-delivery-system/index.html
```

Or simply **double-click `index.html`** in Finder.

---

## 🎯 Complete User Journey

### **Step 1: Create an Account** ✅

1. Click **"Login"** in the top right
2. Click **"Register here"** at the bottom
3. Fill in your details:
   - Full Name: `John Doe`
   - Email: `john@example.com`
   - Phone: `+1234567890`
   - Password: `password123`
4. Click **"Register"**

You're now logged in! Your avatar appears in the top right.

---

### **Step 2: Browse Restaurants** 🍽️

1. Click **"Restaurants"** in the navigation
2. If no restaurants exist, click **"Create Sample Restaurant"**
3. This creates **"Pizza Palace"** with 3 menu items
4. Click on the restaurant card to view details

---

### **Step 3: Order Food** 🛒

1. Browse the menu items
2. Click **"Add to Cart"** on items you want
3. Notice the cart icon (🛒) updates with item count
4. Add multiple items if you want
5. Click the **cart icon** to view your cart

---

### **Step 4: Checkout** 💳

1. In the cart sidebar, click **"Proceed to Checkout"**
2. Fill in delivery address:
   - Address: `123 Main Street`
   - City: `New York`
   - State: `NY`
   - Pincode: `10001`
3. Add special instructions (optional): `Extra cheese please!`
4. Select payment method (Card, UPI, Wallet, or COD)
5. Click **"Place Order"**

---

### **Step 5: Track Your Order** 📦

1. After order is placed, you'll see confirmation
2. Click **"My Orders"** in navigation
3. View all your orders with:
   - Order ID
   - Status (PENDING → CONFIRMED → PREPARING → OUT_FOR_DELIVERY → DELIVERED)
   - Items ordered
   - Total amount
   - Order date/time

---

## 🎬 Quick Demo Flow

**Complete order in 2 minutes:**

```
1. Open index.html
2. Click "Login" → "Register here"
3. Register as John Doe
4. Click "Restaurants"
5. Click "Create Sample Restaurant"
6. Click on "Pizza Palace" card
7. Add 2-3 items to cart
8. Click cart icon (🛒)
9. Click "Proceed to Checkout"
10. Fill address details
11. Click "Place Order"
12. View order in "My Orders"
```

---

## 🎨 Features Included

### **Customer Features**
✅ User registration & login  
✅ Browse restaurants  
✅ Search restaurants by name/cuisine  
✅ View restaurant menus  
✅ Add items to cart  
✅ Adjust quantities in cart  
✅ Place orders  
✅ Multiple payment methods  
✅ Order history  
✅ Order status tracking  

### **Technical Features**
✅ Responsive design (mobile & desktop)  
✅ Local storage for cart persistence  
✅ Session management  
✅ Real-time cart updates  
✅ Professional UI/UX  
✅ Full integration with backend APIs  
✅ Error handling  

---

## 📱 Application Pages

| Page | Purpose | Access |
|------|---------|--------|
| **Home** | Landing page with how it works | Default page |
| **Restaurants** | Browse all restaurants | Click "Restaurants" |
| **Restaurant Detail** | View menu & add to cart | Click any restaurant card |
| **Login** | User authentication | Click "Login" |
| **Register** | Create new account | From login page |
| **Checkout** | Place order with address | From cart |
| **My Orders** | View order history | Click "My Orders" (when logged in) |

---

## 🎯 Presenting to Others

### **Live Demo Script:**

**1. Introduction (30 seconds)**
> "This is FoodExpress, a full-stack food delivery platform built with Spring Boot microservices and a modern web frontend."

**2. User Flow (2 minutes)**
> - "Let me create an account..." [Register]
> - "Now I'll browse restaurants..." [Click Restaurants]
> - "I'll create a sample restaurant with menu..." [Create Sample]
> - "Let's add some items to my cart..." [Add 2-3 items]
> - "Now checkout and place the order..." [Fill form, Place Order]
> - "And here's my order history..." [My Orders]

**3. Technical Highlights (1 minute)**
> - "The frontend is a responsive single-page application"
> - "It integrates with 6 backend microservices"
> - "Services include: User, Restaurant, Order, Payment, Delivery, Notification"
> - "All registered with Eureka service discovery"
> - "Communication via API Gateway on port 8080"
> - "Event-driven with RabbitMQ for notifications"

**4. Architecture (30 seconds)**
> - Show Eureka dashboard: http://localhost:8761
> - Show RabbitMQ: http://localhost:15672
> - Show Zipkin traces: http://localhost:9411

---

## 🔍 Backend Integration Points

The web app integrates with these APIs:

```javascript
// User Management
POST /api/users/register
GET  /api/users
GET  /api/users/{id}/addresses
POST /api/users/{id}/addresses

// Restaurants
GET  /api/restaurants
POST /api/restaurants
GET  /api/restaurants/{id}/menu-items
POST /api/restaurants/{id}/menu-items

// Shopping Cart
POST /api/carts

// Orders
POST /api/orders
GET  /api/orders/user/{userId}
GET  /api/orders/{id}

// Payments
POST /api/payments/initiate
POST /api/payments/{id}/process
```

All requests go through **API Gateway** at `localhost:8080`

---

## 🎨 UI/UX Features

### **Modern Design**
- Clean, professional interface
- Responsive grid layouts
- Smooth animations & transitions
- Color-coded status badges
- Icon-based navigation

### **User Experience**
- Persistent cart (saved in browser)
- Real-time cart counter
- Form validation
- Loading states
- Success/error alerts
- Empty state messages
- Search functionality

### **Mobile Responsive**
- Works on desktop, tablet, mobile
- Adaptive grid layouts
- Touch-friendly buttons
- Responsive navigation

---

## 🚀 Running the Complete System

### **1. Start All Services**
```bash
cd /Users/abbhatia/Desktop/deepshi/food-delivery-system
./start-all-services.sh
```

### **2. Open the Application**
```bash
open index.html
```

### **3. Monitor the System**
- **Eureka Dashboard**: http://localhost:8761
- **RabbitMQ**: http://localhost:15672 (guest/guest)
- **Zipkin Tracing**: http://localhost:9411
- **API Gateway**: http://localhost:8080

---

## 💡 Pro Tips

### **For Demo/Presentation:**

1. **Pre-create data:**
   - Register 2-3 users
   - Create 3-4 restaurants
   - Add diverse menu items
   - Place 1-2 sample orders

2. **Keep dashboards open:**
   - Eureka (show all services)
   - RabbitMQ (show message flow)
   - Zipkin (show request traces)

3. **Highlight features:**
   - Service discovery
   - Load balancing
   - Distributed tracing
   - Event-driven notifications
   - Microservices architecture

### **Common Demo Flow:**

```
Browser 1: Main App (index.html)
Browser 2: Eureka Dashboard
Browser 3: RabbitMQ Dashboard

Show:
1. User registration → Check Eureka (USER-SERVICE)
2. Browse restaurants → Check Eureka (RESTAURANT-SERVICE)  
3. Place order → Check RabbitMQ (messages)
4. View order → Check Zipkin (trace)
```

---

## 🎓 What Makes This Production-Ready?

✅ **Professional UI/UX** - Looks like a real product  
✅ **Complete Features** - Full user journey implemented  
✅ **Responsive Design** - Works on all devices  
✅ **Error Handling** - Graceful failures with user feedback  
✅ **Session Management** - User login persists  
✅ **Cart Persistence** - Cart saved across page reloads  
✅ **Real API Integration** - Not mocked, uses actual backend  
✅ **Scalable Architecture** - Microservices with service discovery  
✅ **Event-Driven** - Asynchronous communication  
✅ **Monitoring** - Distributed tracing with Zipkin  

---

## 📊 System Architecture

```
┌─────────────────────────────────────────────────────┐
│                  User Browser                        │
│              (index.html - SPA)                      │
└────────────────────┬────────────────────────────────┘
                     │ HTTP Requests
                     ▼
┌─────────────────────────────────────────────────────┐
│          API Gateway (Port 8080)                     │
└────────┬───────────┬──────────┬──────────┬──────────┘
         │           │          │          │
    ┌────▼───┐  ┌───▼────┐ ┌──▼─────┐ ┌──▼────────┐
    │ User   │  │ Rest.  │ │ Order  │ │ Payment   │
    │Service │  │Service │ │Service │ │Service    │
    └────┬───┘  └───┬────┘ └──┬─────┘ └──┬────────┘
         │          │          │          │
    ┌────▼──────────▼──────────▼──────────▼─────┐
    │    Eureka Service Registry (8761)          │
    └────────────────────────────────────────────┘
         │          │          │          │
    ┌────▼───┐  ┌───▼────┐ ┌──▼─────┐ ┌──▼────────┐
    │Postgres│  │MongoDB │ │Redis   │ │RabbitMQ   │
    └────────┘  └────────┘ └────────┘ └───────────┘
```

---

## 🎉 Success Checklist

Before presenting, verify:

- [ ] All 9 services running (`./start-all-services.sh`)
- [ ] Eureka shows 6 services (http://localhost:8761)
- [ ] Web app opens successfully (`index.html`)
- [ ] Can register a new user
- [ ] Can create restaurant & menu items
- [ ] Can add items to cart
- [ ] Can place an order
- [ ] Can view order history
- [ ] RabbitMQ receives messages
- [ ] Zipkin shows request traces

---

## 🛑 Stopping the System

```bash
./stop-all-services.sh
```

---

**You now have a complete, production-ready food delivery application that anyone can use!** 🚀

Perfect for:
- Portfolio demonstrations
- Technical interviews
- Academic projects
- Learning microservices
- Client presentations

---

*Last Updated: April 14, 2026*  
*FoodExpress - Built with Spring Boot Microservices*
