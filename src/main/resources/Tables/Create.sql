CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE IF NOT EXISTS pets (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    user_id UUID NOT NULL,
    pet_name VARCHAR(255),
    breed_name VARCHAR(255),
    weight VARCHAR(50),
    gender VARCHAR(20),
    date_of_birth VARCHAR(50),
    price DECIMAL(19, 2),
    certified BOOLEAN,
    vaccinated BOOLEAN,
    owner_name VARCHAR(255),
    phone_number VARCHAR(20),
    transportation BOOLEAN DEFAULT FALSE,
    description TEXT,
    listing_type VARCHAR(50),
    status BOOLEAN,
    category VARCHAR(50),
    availability VARCHAR(50),
    proven BOOLEAN DEFAULT FALSE,

    -- from BasicEntity
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS image_documents (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,

    user_id UUID ,
    user_profile_id UUID,

    pet_id UUID,
    kennel_id UUID,
    kennel_name VARCHAR(255),

    hospital_id UUID,
    boarding_service_id UUID,
    grooming_id UUID,
    walking_service_id UUID,
    trainer_id UUID,

    adoption_id UUID,
    document_id UUID,
    transport_id UUID,
    agency_transport_id UUID,
    dog_show_event_id UUID,
    dog_show_id UUID,

    image_path VARCHAR(500),
    type VARCHAR(100),
    file_name VARCHAR(255),

    -- Common fields (BasicEntity)
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS adoption (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    user_id UUID NOT NULL,
    -- Pet Information
    breed VARCHAR(255),
    gender VARCHAR(20),
    age VARCHAR(50),
    pet_location VARCHAR(255),
    reason TEXT,
    -- Person Details
    full_name VARCHAR(255),
    phone_number VARCHAR(20),
    location VARCHAR(255),
    -- from BasicEntity
        active BOOLEAN DEFAULT TRUE,
        is_delete BOOLEAN DEFAULT FALSE,
        created_by UUID,
        modified_by UUID,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);



CREATE TABLE IF NOT EXISTS kennel (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    user_id UUID NOT NULL,
    kennel_name VARCHAR(255) NOT NULL,
    owner_name VARCHAR(255) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    location VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    active BOOLEAN DEFAULT TRUE ,
    is_delete BOOLEAN DEFAULT FALSE ,
    created_by UUID ,
    modified_by UUID ,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE IF NOT EXISTS kennel_media (
    uuid UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    kennel_id UUID NOT NULL,
    kennel_name VARCHAR(255),
    image_key VARCHAR(255) NOT NULL,
    is_certificate BOOLEAN DEFAULT FALSE,
    is_banner BOOLEAN DEFAULT FALSE,
    is_gallery BOOLEAN DEFAULT FALSE,
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE IF NOT EXISTS kennel_service (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,

    user_id UUID,
    kennel_id UUID,

    service_name VARCHAR(255) NOT NULL,
    service_type VARCHAR(50),

    hospital_id UUID,
    grooming_id UUID,
    walking_service_id UUID,
    transport_id UUID,

    duration_minutes INTEGER  CHECK (duration_minutes > 0),

    price DECIMAL(10, 2) ,

    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,

    created_by UUID,
    modified_by UUID,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);



CREATE TABLE IF NOT EXISTS kennel_timings (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,

    kennel_id UUID,
    user_id UUID,
    hospital_id UUID,
    grooming_id UUID,
    walking_service_id UUID,
    boarding_service_id UUID,
    trainer_id UUID,
    transport_id UUID,
    agency_transport_id UUID,

    -- Days: 1 = Monday, 7 = Sunday
    start_day SMALLINT,
    end_day SMALLINT,

    start_time TIME NOT NULL,
    end_time TIME NOT NULL,

    -- Weekly holidays (array of days)
    weekly_holidays SMALLINT[],

    -- Common fields (BasicEntity)
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);



CREATE TABLE IF NOT EXISTS grooming (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,

    user_id UUID NOT NULL,
    kennel_id UUID,

    shop_name VARCHAR(255),
    owner_name VARCHAR(255),
    shop_address VARCHAR(255),

    max_price BIGINT,
    min_price BIGINT,
    price BIGINT,

    phone_number VARCHAR(20),
    email_address VARCHAR(255),


    description TEXT,
    contact_person VARCHAR(255),

    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,

    created_by UUID,
    modified_by UUID,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS my_pet (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,

    user_id UUID,
    kennel_id UUID,

    pet_name VARCHAR(255),
    breed VARCHAR(255),
    gender VARCHAR(20),
    date_of_birth VARCHAR(50),

    weight VARCHAR(50),
    color VARCHAR(50),

    description TEXT,
    behavior TEXT,

    microchip VARCHAR(100),

    owner_name VARCHAR(255),
    contact_number VARCHAR(50),

    is_certified BOOLEAN DEFAULT FALSE,

    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,

    created_by UUID,
    modified_by UUID,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE IF NOT EXISTS pet_media (
    uuid UUID PRIMARY KEY DEFAULT uuid_generate_v4(),

    pet_id UUID NOT NULL,
    pet_name VARCHAR(255),

    image_key VARCHAR(255) NOT NULL,

    is_certificate BOOLEAN,
    is_pet_image BOOLEAN,
    is_gallery BOOLEAN,
    is_kennel BOOLEAN DEFAULT FALSE,

    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,

    created_by UUID,
    modified_by UUID,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);



CREATE TABLE IF NOT EXISTS pet_scheduler (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    pet_id UUID NOT NULL,
    schedule_title VARCHAR(255) NOT NULL,
    reminder_date DATE NOT NULL,
    description TEXT,
    email VARCHAR(255) NOT NULL,
    email_sent BOOLEAN DEFAULT FALSE,
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);





CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone VARCHAR(50),
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    photo TEXT,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS otp (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    otp_code VARCHAR(10) NOT NULL,
    otp_expiry TIMESTAMP,
    otp_verified BOOLEAN DEFAULT FALSE,
    user_id UUID NOT NULL,

    -- From BasicEntity
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE  IF NOT EXISTS roles (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    role_name VARCHAR(255) NOT NULL,
    description TEXT,
    default_role BOOLEAN DEFAULT FALSE,

    -- From BasicEntity
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE  IF NOT EXISTS permissions (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    permission_name VARCHAR(255) NOT NULL,
    module_id UUID,
    module_name VARCHAR(255),
    screen_id UUID,
    screen_name VARCHAR(255),
    submodule_name VARCHAR(255),
    description TEXT,
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE
);

CREATE TABLE  IF NOT EXISTS screens (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    screen_name VARCHAR(255) NOT NULL,
    description TEXT,
    submodule_name VARCHAR(255),
    module_id UUID,
    module_name VARCHAR(255),
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE
);

CREATE TABLE  IF NOT EXISTS modules (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    module_name VARCHAR(255) NOT NULL,
    description TEXT,
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE
);

CREATE TABLE  IF NOT EXISTS roles_and_permissions (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    role_id UUID NOT NULL,
    role_name VARCHAR(255),
    permission_id UUID NOT NULL,
    permission_name VARCHAR(255),
    screen_id UUID,
    screen_name VARCHAR(255),
    submodule_name VARCHAR(255),
    module_name VARCHAR(255),
    module_id UUID,

    -- From BasicEntity
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE  IF NOT EXISTS user_role (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    role_id UUID NOT NULL,
    role_name VARCHAR(255),
    user_id UUID NOT NULL,
    user_name VARCHAR(255),
    login_role BOOLEAN,

    -- from BasicEntity
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE IF NOT EXISTS jwt_tokens (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    user_id UUID NOT NULL,
    token TEXT NOT NULL,
    refresh_token TEXT NOT NULL,
    token_expiry TIMESTAMP,
    refresh_token_expiry TIMESTAMP,
    is_revoked BOOLEAN DEFAULT FALSE,
    token_type VARCHAR(50),

    -- From BasicEntity
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE IF NOT EXISTS vaccination (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    user_id UUID,
    pet_id UUID NOT NULL,
    kennel_id UUID,

    -- Vaccination Information
    vaccine_name VARCHAR(255) NOT NULL,
    taken_date DATE,
    next_due_date DATE,
    description TEXT,

    -- Medical Information
    medical_issue TEXT,
    medicines TEXT,

    -- Contact Information
    email VARCHAR(255),
    email_sent BOOLEAN DEFAULT FALSE,

    -- from BasicEntity
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);



CREATE TABLE IF NOT EXISTS agency_transport_service (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,

    user_id UUID NOT NULL,

    transport_name VARCHAR(150) NOT NULL,
    vehicle_type VARCHAR(100) NOT NULL,
    capacity INT NOT NULL CHECK (capacity > 0),

    description TEXT,
    contact_person VARCHAR(150),

    pricing_type VARCHAR(20) NOT NULL ,

    email VARCHAR(150),
    phone_number VARCHAR(20),
    duration VARCHAR(100),


    fixed_price NUMERIC(10,2),

    start_location VARCHAR(150),
    end_location VARCHAR(150),
    start_boarding_point varchar(150) NULL,
    end_boarding_point varchar(150) NULL,

     active BOOLEAN DEFAULT TRUE,
     is_delete BOOLEAN DEFAULT FALSE,
     created_by UUID,
     modified_by UUID,
     created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
     modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);



CREATE TABLE IF NOT EXISTS agency_transport_stop (
    uuid UUID DEFAULT gen_random_uuid() PRIMARY KEY,

    agency_transport_id UUID NOT NULL,

    stop_name VARCHAR(150) NOT NULL,
    stop_order INT NOT NULL,
    stop_price NUMERIC(10,2) NOT NULL,

    duration_time VARCHAR(255),

    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE IF NOT EXISTS agency_transport_specialization (
    uuid UUID DEFAULT gen_random_uuid() PRIMARY KEY,

    agency_transport_id UUID NOT NULL,

    specialization_name VARCHAR(150) NOT NULL,
    description TEXT,

    -- Common audit columns
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP


);

CREATE TABLE IF NOT EXISTS appointment (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,

    user_id UUID NOT NULL,               -- customer who booked
    shop_id UUID NOT NULL,   -- grooming / kennel / hospital / etc
    shop_name VARCHAR(255) NOT NULL,

    booking_date DATE NOT NULL,

    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    duration_minutes INT NOT NULL,
    service_start_time TIME NOT NULL,
    service_end_time TIME NOT NULL,

    booked BOOLEAN DEFAULT FALSE,          -- true = confirmed, false = cancelled
    pending BOOLEAN DEFAULT TRUE,
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,

    created_by UUID,
    modified_by UUID,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);



CREATE TABLE IF NOT EXISTS appointment_service (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,

    appointment_id UUID NOT NULL,      -- FK to appointment
    service_id UUID NOT NULL,          -- original service UUID

    service_name VARCHAR(255) NOT NULL,
    service_duration_minutes INT NOT NULL,
    service_price NUMERIC(10,2) NOT NULL,

    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,

    created_by UUID,
    modified_by UUID,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP


);



CREATE TABLE IF NOT EXISTS appointment_payment (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,

    user_id UUID,
    appointment_id UUID,
    shop_id UUID,

    total_payment NUMERIC(10, 2),

    payed BOOLEAN DEFAULT TRUE,
    failed BOOLEAN DEFAULT FALSE,
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);



CREATE TABLE IF NOT EXISTS booking_manager (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,

    user_id UUID NOT NULL,               -- user who made the booking
    shop_owner_id UUID NOT NULL,            -- shop owner user id
    shop_id UUID NOT NUll,
    name VARCHAR(255) NOT NULL,             -- user name
    appointment_id UUID NOT  NULL,

    booking_date DATE NOT NULL,             -- booking date
    booking_time TIME NOT NULL,             -- booking time

    location VARCHAR(255),                  -- service location
    shop_name VARCHAR(255) NOT NULL,
    service_name VARCHAR(255) NOT NULL,     -- name of the service
    service_type VARCHAR(50),
    service_id UUID NOT NULL,               -- reference to service

    accepted BOOLEAN DEFAULT FALSE,          -- booking accepted
    rejected BOOLEAN ,          -- booking rejected

    -- Common audit columns
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE IF NOT EXISTS service_booking (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    user_id UUID NOT NULL,

    grooming_id UUID,
    walking_id UUID,

    booking_date DATE NOT NULL,
    booking_time TIME,

    pickup BOOLEAN,
    service_id UUID,
    walker_id UUID,
    service_price NUMERIC(10,2),

    -- From BasicEntity
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);



CREATE TABLE IF NOT EXISTS user_profile (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    user_id UUID NOT NULL ,         -- link to user
    full_name VARCHAR(255) NOT NULL,     -- required
    email VARCHAR(255),                   -- optional
    address VARCHAR(500),                 -- optional

    -- Common audit columns like BasicEntity
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE IF NOT EXISTS boarding_service (
    uuid UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    center_name VARCHAR(255),
    location VARCHAR(255),
    description TEXT,
    user_id UUID,
    price DECIMAL(10, 2),
    capacity INTEGER,
    unit VARCHAR(50),
    contact VARCHAR(50),
    email VARCHAR(255),

   active BOOLEAN default true,
                  is_delete BOOLEAN default false,
                  created_by UUID,
                  modified_by UUID,
                  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                  modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE IF NOT EXISTS boarding_capacity (
    uuid UUID PRIMARY KEY DEFAULT uuid_generate_v4(),

    boarding_id UUID,
    boarding_name VARCHAR(255),

    appointment_id UUID,

    room_number VARCHAR(50),

    date_start TIMESTAMP,
    date_end TIMESTAMP,

    booked BOOLEAN DEFAULT false,

    active BOOLEAN DEFAULT true,
    is_delete BOOLEAN DEFAULT false,

    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP

);



CREATE TABLE IF NOT EXISTS boarding_amenity (
        uuid UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    boarding_service_id UUID,
    service_name VARCHAR(255),
    description TEXT,

     active BOOLEAN default true,
                      is_delete BOOLEAN default false,
                      created_by UUID,
                      modified_by UUID,
                      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                      modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);



CREATE TABLE IF NOT EXISTS dog_show_event (
    uuid UUID DEFAULT gen_random_uuid() PRIMARY KEY,

    user_id UUID NOT NULL,

    event_name VARCHAR(150) NOT NULL,
    location VARCHAR(200) NOT NULL,
    event_date DATE NOT NULL,

    description TEXT,

    -- Basic Fields (Same Pattern)
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE IF NOT EXISTS trainers (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    user_id UUID NOT NULL,

    trainer_name VARCHAR(255),
    location VARCHAR(255),
    experience VARCHAR(100),
    about_trainer TEXT,

    phone_number VARCHAR(20),
    email VARCHAR(255),
    is_certified BOOLEAN DEFAULT FALSE,

    -- Training levels
    basic BOOLEAN DEFAULT FALSE,
    intermediate BOOLEAN DEFAULT FALSE,
    advanced BOOLEAN DEFAULT FALSE,

    -- Age groups
    puppies BOOLEAN DEFAULT FALSE,
    adult BOOLEAN DEFAULT FALSE,
    senior BOOLEAN DEFAULT FALSE,

    -- Breed sizes
    small_breed BOOLEAN DEFAULT FALSE,
    medium_breed BOOLEAN DEFAULT FALSE,
    large_breed BOOLEAN DEFAULT FALSE,
    giant_breed BOOLEAN DEFAULT FALSE,


    -- BasicEntity
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);




CREATE TABLE IF NOT EXISTS trainer_media (
    uuid UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    trainer_id UUID NOT NULL,
    trainer_name VARCHAR(255),

    image_key VARCHAR(255) NOT NULL,

    is_certificate BOOLEAN DEFAULT FALSE,
    is_banner BOOLEAN DEFAULT FALSE,
    is_profile BOOLEAN DEFAULT FALSE,


    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,

    created_by UUID,
    modified_by UUID,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);



CREATE TABLE IF NOT EXISTS trainer_packages (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    trainer_id UUID NOT NULL,

    mode VARCHAR(50),            -- online / offline / both
    summary TEXT,
    duration VARCHAR(100),

    online_price DECIMAL(19, 2),
    offline_price DECIMAL(19, 2),

     -- BasicEntity
        active BOOLEAN DEFAULT TRUE,
        is_delete BOOLEAN DEFAULT FALSE,
        created_by UUID,
        modified_by UUID,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);





CREATE TABLE IF NOT EXISTS user_documents (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,

    user_id UUID NOT NULL,

    document_name VARCHAR(255) NOT NULL,
    document_date DATE NOT NULL,

    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,

    created_by UUID,
    modified_by UUID,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);








CREATE TABLE IF NOT EXISTS walking_service (
    uuid UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL,
    service_name VARCHAR(255) NOT NULL,
    about TEXT,
    location VARCHAR(255),
    pick_up BOOLEAN,

    email VARCHAR(255),
    phone_number VARCHAR(20),

    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS walkers (
    uuid UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(255) NOT NULL,
    location VARCHAR(255),
    experience VARCHAR(255),
    walking_service_id UUID REFERENCES walking_service(uuid),

    active BOOLEAN default true,
               is_delete BOOLEAN default false,
               created_by UUID,
               modified_by UUID,
               created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
               modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE IF NOT EXISTS breed (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    group_name VARCHAR(255),
    active BOOLEAN DEFAULT TRUE,
    is_popular BOOLEAN DEFAULT FALSE
);


CREATE TABLE IF NOT EXISTS about_dog (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,

    name VARCHAR(100) NOT NULL,
    image_path VARCHAR(500),
    description TEXT,
    weight VARCHAR(50),
    lifespan VARCHAR(50),
    training_level VARCHAR(20),

    overview TEXT,
    temperament VARCHAR(100),
    good_with_kids BOOLEAN,

    common_health_issues TEXT,
    grooming_requirements TEXT,
    exercise_needs TEXT,
    training_tips TEXT
);



CREATE TABLE IF NOT EXISTS pre_book (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    pet_id UUID NOT NULL,
    user_id UUID NOT NULL,
    accept BOOLEAN DEFAULT FALSE,
    reject BOOLEAN DEFAULT FALSE,
    link_to_list BOOLEAN DEFAULT FALSE,
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS subscription_service (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    service_name VARCHAR(255),
    description TEXT,
    duration_month VARCHAR(50),
    price NUMERIC(10, 2),
    paypal_plan_id VARCHAR(255),
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS user_subscriptions (
    uuid UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL,
    service_id UUID NOT NULL,
    paypal_subscription_id VARCHAR(255),
    status VARCHAR(50),
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS hospital (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    user_id UUID,
    hospital_name VARCHAR(255),
    owner_name VARCHAR(255),
    contact_number VARCHAR(50),
    location VARCHAR(255),
    about_us TEXT,

    -- inherited from BasicEntity
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);



CREATE TABLE IF NOT EXISTS boarding_appointment_booking (
    uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    user_id UUID,
    shop_id UUID,
    shop_name VARCHAR(255),
    from_date TIMESTAMP,
    to_date TIMESTAMP,
    number_of_dogs INTEGER,
    special_instruction TEXT,
    -- from BasicEntity
    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);



CREATE TABLE IF NOT EXISTS meals (
       uuid UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
       user_id UUID,
       meal_name VARCHAR(255),
       price NUMERIC(10, 2),
       description TEXT,

       active BOOLEAN DEFAULT TRUE,
       is_delete BOOLEAN DEFAULT FALSE,
       created_by UUID,
       modified_by UUID,
       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
       modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS ingredients (
       uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
       meal_id UUID NOT NULL,
       name VARCHAR(255) NOT NULL,
       description TEXT,

       active BOOLEAN DEFAULT TRUE,
       is_delete BOOLEAN DEFAULT FALSE,

       created_by UUID,
       modified_by UUID,
       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
       modified_at TIMESTAMP

);

CREATE TABLE IF NOT EXISTS food_images (
      uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
      user_id UUID,
      meal_image_id UUID,
      image_path VARCHAR(500),
      file_name VARCHAR(255),
      type VARCHAR(100),

      active BOOLEAN DEFAULT TRUE,
      is_delete BOOLEAN DEFAULT FALSE,

      created_by UUID,
      modified_by UUID,

      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
      modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS cart (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    order_status VARCHAR(50),

    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,

    created_by UUID,
    modified_by UUID,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE IF NOT EXISTS cart_items (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    cart_id UUID NOT NULL,
    meal_id UUID NOT NULL,

    quantity INT NOT NULL,
    price NUMERIC(10,2),
    total_price NUMERIC(10,2),

    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,

    created_by UUID,
    modified_by UUID,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE IF NOT EXISTS trainer_appointments (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL,
    trainer_id UUID NOT NULL,

    trainer_name VARCHAR(255),

    package_id UUID,
    training_mode VARCHAR(255),
    package_duration VARCHAR(100),

    training_start_date DATE,

    breed VARCHAR(255),
    pet_name VARCHAR(255),

    instruction TEXT,

    price NUMERIC(10,2),

    active BOOLEAN DEFAULT TRUE,
    is_delete BOOLEAN DEFAULT FALSE,

    created_by UUID,
    modified_by UUID,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE IF NOT EXISTS orders (
                        uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                        user_id UUID,
                        address_id UUID,
                        total_amount NUMERIC(10,2),
                        status VARCHAR(50),
                        payment_status VARCHAR(50),
                        preferred_start_time TIMESTAMP,
                        preferred_end_time TIMESTAMP,
                        is_weekly BOOLEAN,
                        instructions TEXT,
                        final_amount NUMERIC(10,2),
                        delivery_charge NUMERIC(10,2),
                        discount_amount NUMERIC(10,2),

                        active BOOLEAN default true,
                        is_delete BOOLEAN default false,
                        created_by UUID,
                        modified_by UUID,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS payment (
                         uuid UUID PRIMARY KEY DEFAULT uuid_generate_v4(),

                         user_id UUID NOT NULL,
                         order_id UUID NOT NULL,

                         amount NUMERIC(10,2) NOT NULL,
                         payment_status VARCHAR(50),
                         paypal_order_id VARCHAR(255),
                         active BOOLEAN default true,
                         is_delete BOOLEAN default false,
                         created_by UUID,
                         modified_by UUID,
                         created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                         modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS subscription_coupons (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    subscription_id UUID,
    coupon_code VARCHAR(100),
    discount_percentage NUMERIC(5,2),
    expiry_date TIMESTAMP,

    active BOOLEAN DEFAULT true,
    is_delete BOOLEAN DEFAULT false,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS user_subscription_purchases (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID,
    subscription_id UUID,
    plan_id UUID,
    coupon_id UUID,

    original_price NUMERIC(10,2),
    discount_amount NUMERIC(10,2),
    final_price NUMERIC(10,2),

    payment_status VARCHAR(50), -- PENDING, COMPLETED, FAILED
    purchase_date TIMESTAMP,

    -- Fields from BasicEntity (assumed based on your coupon table)
    active BOOLEAN DEFAULT true,
    is_delete BOOLEAN DEFAULT false,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE IF NOT EXISTS subscription_plans (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    subscription_id UUID,
    plan_name VARCHAR(150),
    duration_month VARCHAR(50),
    price NUMERIC(10,2),

    active BOOLEAN DEFAULT true,
    is_delete BOOLEAN DEFAULT false,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS admin_subscriptions (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    name VARCHAR(150),
    description TEXT,

    active BOOLEAN DEFAULT true,
    is_delete BOOLEAN DEFAULT false,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE IF NOT EXISTS patient (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    id_number VARCHAR(100) UNIQUE,
    registration_date DATE DEFAULT CURRENT_DATE,
    name VARCHAR(255) NOT NULL,
    phone_number VARCHAR(20),
    age INTEGER,
    gender VARCHAR(50),
    occupation VARCHAR(255),
    address TEXT,

    active BOOLEAN DEFAULT true,
    is_delete BOOLEAN DEFAULT false,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS case_sheet (
    uuid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    patient_id UUID NOT NULL REFERENCES patient(uuid),
    visit_date DATE DEFAULT CURRENT_DATE,

    present_complaints TEXT,

    height NUMERIC(5,2),
    weight NUMERIC(5,2),
    blood_pressure VARCHAR(50),
    heart_rate INTEGER,
    respiratory_rate INTEGER,
    temperature NUMERIC(4,1),

    obg_history TEXT,

    appetite VARCHAR(100),
    sleep VARCHAR(100),
    bowel VARCHAR(100),
    micturition VARCHAR(100),
    thirst VARCHAR(100),
    addiction VARCHAR(255),

    gpe TEXT,
    systemic_examination TEXT,

    pulse_lu VARCHAR(255),
    pulse_li VARCHAR(255),
    pulse_st VARCHAR(255),
    pulse_sp VARCHAR(255),
    pulse_tw VARCHAR(255),
    pulse_pc VARCHAR(255),
    pulse_ht VARCHAR(255),
    pulse_si VARCHAR(255),
    pulse_liv VARCHAR(255),
    pulse_gb VARCHAR(255),
    pulse_ub VARCHAR(255),
    pulse_kid VARCHAR(255),

    final_diagnosis TEXT,
    doctor_signature VARCHAR(255),

    active BOOLEAN DEFAULT true,
    is_delete BOOLEAN DEFAULT false,
    created_by UUID,
    modified_by UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

