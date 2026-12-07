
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

import StudentFilters from "./StudentFilters.jsx";

import {
    DEFAULT_STUDENT_FILTERS
} from "../../utils/studentUtils.js";


function renderFilters(onApply) {

    return render(

        <StudentFilters
            filters={{ ...DEFAULT_STUDENT_FILTERS }}
            domains={[
                {
                    domainId: 2,
                    program: "M.Tech CSE",
                    batch: 2026
                }
            ]}
            specialisations={[
                {
                    specialisationId: 1,
                    name: "Theory & Systems"
                }
            ]}
            onApply={onApply}
        />
    );
}


describe("StudentFilters", () => {

    it("applies filters only after submission", async () => {

        const onApply = vi.fn();

        const user = userEvent.setup();

        renderFilters(onApply);


        await user.type(

            screen.getByLabelText("Search students"),

            "Rahul"
        );

        await user.click(

            screen.getByRole("button", {
                name: "Eligible"
            })
        );

        await user.selectOptions(

            screen.getByLabelText("Domain"),

            "2"
        );

        expect(onApply).not.toHaveBeenCalled();


        await user.click(

            screen.getByRole("button", {
                name: "Apply filters"
            })
        );


        expect(onApply).toHaveBeenCalledWith(

            expect.objectContaining({
                search: "Rahul",
                view: "ELIGIBLE",
                domainId: "2"
            })
        );
    });


    it("rejects an invalid CGPA range", async () => {

        const onApply = vi.fn();

        const user = userEvent.setup();

        renderFilters(onApply);


        await user.type(
            screen.getByLabelText("Minimum CGPA"),
            "9"
        );

        await user.type(
            screen.getByLabelText("Maximum CGPA"),
            "8"
        );

        await user.click(

            screen.getByRole("button", {
                name: "Apply filters"
            })
        );


        expect(screen.getByRole("alert"))
            .toHaveTextContent(
                "Maximum CGPA must be at least"
            );

        expect(onApply).not.toHaveBeenCalled();
    });


    it("resets draft and applied filters", async () => {

        const onApply = vi.fn();

        const user = userEvent.setup();

        renderFilters(onApply);


        await user.type(
            screen.getByLabelText("Search students"),
            "Rahul"
        );

        await user.click(

            screen.getByRole("button", {
                name: "Reset filters"
            })
        );


        expect(
            screen.getByLabelText("Search students")
        ).toHaveValue("");

        expect(onApply).toHaveBeenCalledWith(
            DEFAULT_STUDENT_FILTERS
        );
    });

});
