package com.arkhomes.core.domain.model

/**
 * Every person who uses ArkHomes falls into one of these roles. A user can hold multiple roles
 * (e.g. an agent who also owns rental property).
 */
enum class UserRole(val displayName: String, val description: String) {
    TENANT("Tenant", "Find & rent your perfect home"),
    BUYER("Buyer", "Purchase your dream property"),
    LANDLORD("Landlord", "Manage your rental properties"),
    AGENT("Agent / Broker", "List & close deals for clients"),
    PROPERTY_MANAGER("Property Manager", "Manage properties on behalf of owners"),
    LENDER("Lender", "Offer competitive financing solutions"),
    LOAN_OFFICER("Loan Officer", "Guide clients through mortgage options"),
    BUILDER("Builder / Developer", "Showcase new developments & projects"),
    BRAND_ADVERTISER("Brand Advertiser", "Reach millions of home seekers")
}
