import {
    describe,
    it,
    expect,
    vi
} from "vitest";

import {
    render,
    screen
} from "@testing-library/react";

import userEvent from "@testing-library/user-event";

import StudentTable from "./StudentTable.jsx";

import {
    SELECTABLE_STUDENT,
    INELIGIBLE_STUDENT
} from "../../test/studentFixtures.js";


describe("StudentTable", () => {

    it("displays student information and selection eligibility", () => {

        render(

            <StudentTable
                students={[
                    SELECTABLE_STUDENT,
                    INELIGIBLE_STUDENT
                ]}
                onViewDetails={vi.fn()}
                onViewCv={vi.fn()}
                onSelect={vi.fn()}
            />
        );


        expect(screen.getByText("Ananya Rao"))
            .toBeInTheDocument();

        expect(screen.getByText("9.20"))
            .toBeInTheDocument();

        expect(

            screen.getByRole("button", {
                name: "Select Ananya Rao"
            })

        ).toBeEnabled();

        expect(

            screen.getByRole("button", {
                name: "Select Arjun Das"
            })

        ).toBeDisabled();

        expect(

            screen.getByRole("button", {
                name: "View CV for Ananya Rao"
            })

        ).toBeDisabled();
    });


    it("invokes actions for the correct student", async () => {

        const onViewDetails = vi.fn();

        const onSelect = vi.fn();

        const onViewCv = vi.fn();

        const user = userEvent.setup();

        const student = {
            ...SELECTABLE_STUDENT,
            cvAvailable: true
        };


        render(

            <StudentTable
                students={[student]}
                onViewDetails={onViewDetails}
                onViewCv={onViewCv}
                onSelect={onSelect}
            />
        );


        await user.click(

            screen.getByRole("button", {
                name: "View details for Ananya Rao"
            })
        );

        expect(onViewDetails).toHaveBeenCalledWith(1);


        await user.click(

            screen.getByRole("button", {
                name: "View CV for Ananya Rao"
            })
        );

        expect(onViewCv).toHaveBeenCalledWith(student);


        await user.click(

            screen.getByRole("button", {
                name: "Select Ananya Rao"
            })
        );

        expect(onSelect).toHaveBeenCalledWith(student);
    });

});