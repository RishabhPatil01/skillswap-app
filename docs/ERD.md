# ER diagram (text)
users 1─1 wallets 1─* credit_transactions
users 1─* skill_listings | learning_interests | auth_tokens | notifications
swap_requests: requester→users, recipient→users, offered_skill→skill_listings, requested_skill→skill_listings
exchange_sessions: swap_request, teacher→users, learner→users
conversations 1─1 swap_requests; conversations 1─* messages (sender→users)
reviews: session + reviewer (unique), reviewee→users
reports, audit_logs (standalone)
