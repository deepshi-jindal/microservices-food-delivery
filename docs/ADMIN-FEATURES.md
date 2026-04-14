# Admin Dashboard - Enhanced Features

## Overview
The admin dashboard has been enhanced with comprehensive edit functionality for both users and orders.

---

## 🆕 New Features

### 1. Enhanced User Management

**Edit User Details:**
- ✅ **Name** - Update user's display name
- ✅ **Email** - Change user email (with uniqueness validation)
- ✅ **Phone** - Update phone number (with uniqueness validation)
- ✅ **Password** - Change user password (optional - leave blank to keep current)
- ✅ **Role** - Change user role (Customer, Admin, Delivery Driver)
- ✅ **Status** - Update account status (Active, Inactive, Suspended)

**How to Use:**
1. Go to Admin Dashboard → Users tab
2. Click "Edit" button on any user
3. Modify any fields you want to change
4. Leave password blank to keep current password
5. Click "Save Changes"

**Backend API:**
```
PUT /users/{userId}
```

**Request Body:**
```json
{
  "name": "Updated Name",
  "email": "newemail@example.com",
  "phone": "1234567890",
  "password": "newpassword",  // Optional
  "role": "CUSTOMER",
  "status": "ACTIVE"
}
```

---

### 2. Complete Order Management

**Edit Order Details:**
- ✅ **Status** - Update order status (Placed, Confirmed, Preparing, Ready, Picked Up, Delivered, Cancelled)
- ✅ **Payment Status** - Change payment status (Pending, Processing, Completed, Failed, Refunded)
- ✅ **Subtotal** - Modify subtotal amount
- ✅ **Delivery Fee** - Update delivery charges
- ✅ **Tax** - Adjust tax amount
- ✅ **Total Amount** - Change total order amount
- ✅ **Special Instructions** - Edit customer notes/instructions

**How to Use:**
1. Go to Admin Dashboard → Orders tab
2. Click "Edit" button on any order
3. Modify order status, amounts, or instructions
4. Click "Save Changes"

**Backend API:**
```
PUT /orders/{orderId}
```

**Request Body:**
```json
{
  "status": "DELIVERED",
  "paymentStatus": "COMPLETED",
  "subtotal": 50.00,
  "deliveryFee": 5.00,
  "tax": 2.75,
  "totalAmount": 57.75,
  "specialInstructions": "Leave at door"
}
```

---

## 🎨 UI Improvements

### User Edit Modal
- Clean modal dialog with all user fields
- Password field (optional - leave blank to keep current)
- Status dropdown for account management
- Real-time validation
- Success/error messages

### Order Edit Modal
- Comprehensive order editing interface
- Read-only order number (for reference)
- Status dropdowns with all valid states
- Currency input fields for amounts
- Textarea for special instructions
- Auto-calculation support (can be enhanced)

---

## 🔐 Security Considerations

### Password Updates
- **Current Implementation:** Plain text storage (for development)
- **Production Recommendation:** 
  - Hash passwords using BCrypt before storage
  - Add password strength validation
  - Require current password verification
  - Send password change notification emails

### Status Management
- **ACTIVE:** User can login and use the system
- **INACTIVE:** User account disabled temporarily
- **SUSPENDED:** User account blocked due to violations

---

## 📋 Complete API Reference

### User Service Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /users/all | List all users |
| GET | /users/{userId} | Get user by ID |
| PUT | /users/{userId} | Update user details |
| DELETE | /users/{userId} | Delete user |
| POST | /users/register | Register new user |
| POST | /users/login | User login |

### Order Service Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /orders | List all orders |
| GET | /orders/{orderId} | Get order by ID |
| GET | /orders/user/{userId} | Get user's orders |
| PUT | /orders/{orderId} | Update order details |
| PUT | /orders/{orderId}/status | Update order status only |
| DELETE | /orders/{orderId} | Delete order |
| POST | /orders | Create new order |

---

## 🚀 Usage Examples

### Example 1: Update User Password

1. Login to admin dashboard (admin/admin)
2. Navigate to Users tab
3. Find the user and click "Edit"
4. Enter new password in the password field
5. Click "Save Changes"
6. User can now login with the new password

### Example 2: Change Order Status to Delivered

1. Login to admin dashboard
2. Navigate to Orders tab
3. Find the order and click "Edit"
4. Change Status to "Delivered"
5. Change Payment Status to "Completed"
6. Click "Save Changes"
7. Customer will see updated status

### Example 3: Adjust Order Total

1. Edit the order
2. Modify Subtotal, Delivery Fee, or Tax
3. Update Total Amount accordingly
4. Click "Save Changes"
5. Order shows new amounts

---

## 🔧 Technical Implementation

### Frontend (admin.html)

**New Modal Components:**
- `editUserModal` - Enhanced with password and status fields
- `editOrderModal` - Complete order editing interface

**New JavaScript Functions:**
- `openEditUserModal(userId)` - Populates user edit form
- `saveUserChanges()` - Sends PUT request to update user
- `openEditOrderModal(order)` - Populates order edit form
- `saveOrderChanges()` - Sends PUT request to update order
- `closeEditUserModal()` - Closes user modal
- `closeEditOrderModal()` - Closes order modal

### Backend Changes

**User Service:**
- Updated `UpdateUserRequest.java` - Added password and status fields
- Updated `UserService.updateUser()` - Handles password and status updates
- Password validation (uniqueness check for email/phone)

**Order Service:**
- Created `UpdateOrderRequest.java` - Complete order update DTO
- Added `PUT /orders/{orderId}` endpoint in `OrderController`
- Implemented `OrderService.updateOrder()` - Updates all order fields
- Publishes "ORDER_UPDATED" event to RabbitMQ

---

## 📊 Database Impact

### User Updates
Updates to `users` table:
- email, phone, password, role, status fields
- updated_at timestamp auto-updated

Updates to `user_profiles` table:
- name field updated

### Order Updates
Updates to `orders` table:
- status, payment_status
- subtotal, delivery_fee, tax, total_amount
- special_instructions
- updated_at timestamp auto-updated

---

## ✅ Testing Checklist

### User Management
- [ ] Edit user name
- [ ] Change user email (check uniqueness validation)
- [ ] Update phone number (check uniqueness validation)
- [ ] Change password (verify login with new password)
- [ ] Switch user role (Customer ↔ Admin)
- [ ] Change account status (Active ↔ Inactive)
- [ ] Verify validation error messages
- [ ] Test leaving password blank (should keep old password)

### Order Management
- [ ] Update order status through all states
- [ ] Change payment status
- [ ] Modify order amounts
- [ ] Edit special instructions
- [ ] Verify order history shows updates
- [ ] Check that updated_at timestamp changes
- [ ] Verify RabbitMQ receives ORDER_UPDATED event

---

## 🎯 Future Enhancements

### Planned Features
1. **Password Security**
   - Implement BCrypt hashing
   - Add password strength meter
   - Require old password verification
   - Password history to prevent reuse

2. **Order Management**
   - Edit order items
   - Add/remove items from existing orders
   - Refund processing
   - Delivery address modification

3. **Audit Trail**
   - Track who made changes
   - Log all modifications
   - Show change history
   - Rollback capability

4. **Bulk Operations**
   - Bulk user status updates
   - Bulk order status changes
   - Export data to CSV
   - Import users from file

5. **Advanced Features**
   - User activity logs
   - Order analytics
   - Revenue reports
   - Customer insights

---

## 🐛 Known Issues & Limitations

### Current Limitations
1. **Password Storage:** Plain text (dev only - use BCrypt in production)
2. **Validation:** Basic validation only
3. **Permissions:** No role-based access control yet
4. **Audit Trail:** No change tracking
5. **Order Items:** Cannot edit individual items in an order

### Workarounds
- For password security: Implement BCrypt before production
- For order items: Delete and recreate order if needed
- For audit trail: Check database updated_at timestamps

---

## 📱 Access Information

**Admin Dashboard URL:** http://localhost:3001

**Login Credentials:**
- Username: `admin`
- Password: `admin`

**Customer App URL:** http://localhost:3000

---

## 🔄 Deployment

### After Making Changes

**Update User Service:**
```bash
cd user-service
mvn clean package -DskipTests
pkill -9 -f "user-service"
mvn spring-boot:run > /tmp/user-service.log 2>&1 &
```

**Update Order Service:**
```bash
cd order-service
mvn clean package -DskipTests
pkill -9 -f "order-service"
mvn spring-boot:run > /tmp/order-service.log 2>&1 &
```

**Update Admin Dashboard:**
```bash
cd admin-frontend
podman build -t food-delivery-admin-frontend .
podman stop food-delivery-admin-frontend
podman run -d --name food-delivery-admin-frontend \
  --network food-delivery-network \
  -p 3001:80 \
  --replace \
  food-delivery-admin-frontend
```

---

**Last Updated:** April 14, 2026  
**Version:** 2.0  
**Status:** ✅ Fully Operational
