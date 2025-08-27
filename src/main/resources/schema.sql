-- Create the alumni_profiles table if it doesn't exist
CREATE TABLE IF NOT EXISTS alumni_profiles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    "current_role" VARCHAR(255) NOT NULL,
    university VARCHAR(255) NOT NULL,
    location VARCHAR(255),
    linkedin_headline TEXT,
    passout_year INTEGER,
    linkedin_profile_url TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_alumni_university ON alumni_profiles(university);
CREATE INDEX IF NOT EXISTS idx_alumni_current_role ON alumni_profiles("current_role");
CREATE INDEX IF NOT EXISTS idx_alumni_passout_year ON alumni_profiles(passout_year); 